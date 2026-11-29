package com.upn.observatorio.controller;

import com.upn.observatorio.service.ObservabilidadService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import java.util.*;

@RestController
@RequestMapping("/api/mapa")
public class MapaDatosApiController {
 private final JdbcTemplate db;
 private final ObservabilidadService observabilidad;
 public MapaDatosApiController(JdbcTemplate db,ObservabilidadService observabilidad){this.db=db;this.observabilidad=observabilidad;}

 @GetMapping("/datos")
 public List<Map<String,Object>> datos(@RequestParam(defaultValue="2025") int desde,@RequestParam(defaultValue="2025") int hasta,
  @RequestParam(defaultValue="denuncias") String indicador,@RequestParam(defaultValue="Todos") String departamento,
  @RequestParam(defaultValue="Todos") String provincia,@RequestParam(defaultValue="Todos") String distrito,HttpServletRequest request){
  long started=System.nanoTime();String rid=request.getHeader("X-Request-ID"),page=pagePath(request);
  observabilidad.registrar("backend","consulta_iniciada","iniciada",rid,null,page,"consulta_mapa");
  try{
   if(desde<2022||hasta>2025||desde>hasta)throw new IllegalArgumentException("Periodo inválido");
   if(!Set.of("denuncias","robos","hurtos","extorsion","homicidios").contains(indicador))throw new IllegalArgumentException("Indicador inválido");
   List<Object> args=new ArrayList<>();StringBuilder where=new StringBuilder(" WHERE anio BETWEEN ? AND ? ");args.add(desde);args.add(hasta);
   if(!departamento.equals("Todos")){
    if(departamento.equalsIgnoreCase("Lima"))where.append(" AND (UPPER(TRIM(departamento)) IN ('LIMA','LIMA METROPOLITANA','REGION LIMA','REGIÓN LIMA','LIMA PROVINCIAS'))");
    else {where.append(" AND UPPER(TRIM(departamento))=UPPER(TRIM(?))");args.add(departamento);}
   }
   if(!provincia.equals("Todos")){where.append(" AND UPPER(TRIM(provincia))=UPPER(TRIM(?))");args.add(provincia);}
   if(!distrito.equals("Todos")){where.append(" AND UPPER(TRIM(distrito))=UPPER(TRIM(?))");args.add(distrito);}
   String tabla=indicador.equals("homicidios")?"public.obs_homicidios_inei":"public.obs_denuncias_policiales";
   if(!indicador.equals("homicidios")&&indicador.equals("robos"))where.append(" AND (LOWER(modalidad) LIKE '%robo%' OR LOWER(modalidad) LIKE '%robos%')");
   if(!indicador.equals("homicidios")&&indicador.equals("hurtos"))where.append(" AND LOWER(modalidad) LIKE '%hurto%'");
   if(!indicador.equals("homicidios")&&indicador.equals("extorsion"))where.append(" AND (LOWER(modalidad) LIKE '%extorsi%' OR LOWER(modalidad) LIKE '%extorci%')");
   List<Map<String,Object>> rows=db.queryForList("SELECT ubigeo,departamento,provincia,distrito,SUM(cantidad) AS cantidad FROM "+tabla+where+" GROUP BY ubigeo,departamento,provincia,distrito ORDER BY cantidad DESC LIMIT 5000",args.toArray());
   observabilidad.registrar("backend","consulta_exitosa","ok",rid,(System.nanoTime()-started)/1_000_000,page,"consulta_mapa");
   return rows;
  }catch(IllegalArgumentException ex){
   observabilidad.registrar("backend","validacion_fallida","rechazada",rid,(System.nanoTime()-started)/1_000_000,page,"consulta_mapa");throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,ex.getMessage());
  }catch(RuntimeException ex){
   observabilidad.registrar("backend","consulta_error","error",rid,(System.nanoTime()-started)/1_000_000,page,"consulta_mapa");throw ex;
  }
 }
 private String pagePath(HttpServletRequest request){String path=request.getHeader("X-Page-Path");return path!=null&&path.matches("^/[A-Za-z0-9/_-]{0,119}$")&&!path.contains("//")?path:null;}
 @ExceptionHandler(MethodArgumentTypeMismatchException.class)
 public ResponseEntity<Map<String,String>> parametroInvalido(MethodArgumentTypeMismatchException ex,HttpServletRequest request){
  observabilidad.registrar("backend","validacion_fallida","rechazada",request.getHeader("X-Request-ID"),null,pagePath(request),"consulta_mapa");
  return ResponseEntity.badRequest().body(Map.of("error","Parámetro inválido"));
 }
}
