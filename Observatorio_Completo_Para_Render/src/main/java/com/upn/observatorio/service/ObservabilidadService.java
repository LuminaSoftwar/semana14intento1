package com.upn.observatorio.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.OffsetDateTime;
import java.util.*;

@Service
public class ObservabilidadService {
 private static final Logger log=LoggerFactory.getLogger(ObservabilidadService.class);
 private final JdbcTemplate db;
 @Value("${OBS_P07_TRACE_ENABLED:false}")
 private boolean p07TraceEnabled;
 public ObservabilidadService(JdbcTemplate db){this.db=db;}
 public boolean registrarTrazaSgbd(String requestId,String action,int groups){
  if(!p07TraceEnabled)return false;
  if(requestId==null||!requestId.matches("[A-Za-z0-9_-]{1,80}"))return false;
  try {
   return Boolean.TRUE.equals(db.queryForObject(
    "SELECT public.obs_traza_consulta_p07(?, ?, ?)",Boolean.class,requestId,action,groups));
  }catch(DataAccessException ex){
   log.warn("P07 database trace unavailable requestId={} reason={}",requestId,ex.getClass().getSimpleName());
   return false;
  }
 }
 public boolean registrar(String source,String event,String status,String requestId,Long durationMs){
  return registrar(source,event,status,requestId,durationMs,null,null);
 }
 public boolean registrar(String source,String event,String status,String requestId,Long durationMs,String pagePath,String action){
  log.info("observability source={} event={} result={} requestId={}",source,event,status,limitar(requestId,80));
  try { db.update("INSERT INTO public.obs_telemetria_eventos(fuente,tipo_evento,resultado,request_id,duracion_ms,fecha_evento,pagina,accion) VALUES (?,?,?,?,?,now(),?,?)",
    source,event,status,limitar(requestId,80),durationMs,limitar(pagePath,120),limitar(action,80));return true; } catch(DataAccessException ex) { log.warn("telemetry persistence unavailable: {}",ex.getClass().getSimpleName());return false; }
 }
 public int importar(List<RegistroImportado> records){int n=0;for(var r:records){
  if(r==null||!Set.of("server","database").contains(r.source())||r.event()==null||r.event().isBlank()||r.event().length()>80)continue;
  String status=r.status()==null?"observado":limitar(r.status(),40);
  Long ms=r.duration_ms(); if(ms!=null&&(ms<0||ms>86_400_000))ms=null;
  OffsetDateTime at=r.timestamp()==null?null:r.timestamp();
  n+=db.update("INSERT INTO public.obs_telemetria_eventos(fuente,tipo_evento,resultado,request_id,duracion_ms,fecha_evento,importado) VALUES (?,?,?,?,?,COALESCE(?,now()),true) ON CONFLICT DO NOTHING",r.source(),r.event(),status,limitar(r.request_id(),80),ms,at);
 }return n;}
 private String limitar(String s,int n){return s==null?null:s.substring(0,Math.min(n,s.length()));}
 public record RegistroImportado(String source,String event,String status,OffsetDateTime timestamp,Long duration_ms,String request_id){}
}
