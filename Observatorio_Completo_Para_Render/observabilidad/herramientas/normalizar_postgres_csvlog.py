#!/usr/bin/env python3
"""Normaliza CSVLOG, CSV y JSON de Supabase conservando el ID de una traza P07."""
import csv
import datetime
import io
import itertools
import json
import re
import sys


def iso(value):
    try:
        if isinstance(value, (int, float)) and not isinstance(value, bool):
            # Supabase Raw expresa la marca temporal en microsegundos Unix.
            divisor = 1_000_000 if abs(value) >= 100_000_000_000_000 else 1000 if abs(value) >= 100_000_000_000 else 1
            return datetime.datetime.fromtimestamp(value / divisor, datetime.timezone.utc).isoformat().replace('+00:00', 'Z')
        stamp = str(value).strip().replace(' UTC', '+00:00')
        parsed = datetime.datetime.fromisoformat(stamp.replace(' ', 'T', 1))
        if parsed.tzinfo is None:
            parsed = parsed.replace(tzinfo=datetime.timezone.utc)
        return parsed.astimezone(datetime.timezone.utc).isoformat().replace('+00:00', 'Z')
    except (ValueError, TypeError, OverflowError, OSError):
        return None


def emitir(timestamp, severity, message='', event='postgres_log', request_id=None):
    # Solo se extrae la marca controlada para el JSONL.
    marker = re.search(r'\bobs_p07 request_id=([A-Za-z0-9_-]{1,80})(?=\s|$)', str(message))
    if marker:
        request_id = marker.group(1)
        event = 'postgres_consulta_observada'
    item = {'timestamp': iso(timestamp), 'source': 'database', 'event': event,
            'status': severity or 'observed', 'duration_ms': None}
    if request_id and re.fullmatch(r'[A-Za-z0-9_-]{1,80}', str(request_id)):
        item['request_id'] = request_id
    print(json.dumps(item, ensure_ascii=False))


raw = sys.stdin.read().strip()
if not raw:
    raise SystemExit(0)

if raw.startswith(('{', '[')):
    payload = json.loads(raw)
    entries = payload if isinstance(payload, list) else [payload]
    for entry in entries:
        original = entry.get('raw_log_data') or {}
        attributes = original.get('log_attributes') or {}
        emitir(entry.get('timestamp') or original.get('timestamp'),
               entry.get('error_severity') or entry.get('parsed.error_severity')
               or original.get('severity_text') or attributes.get('parsed.error_severity')
               or entry.get('level'),
               entry.get('event_message') or original.get('event_message', ''),
               request_id=entry.get('request_id'))
else:
    reader = csv.reader(io.StringIO(raw))
    first = next(reader)
    if len(first) >= 15 and first[0].lower() not in {'timestamp', 'log_time'}:
        # CSVLOG PostgreSQL estándar, sin encabezado.
        for row in itertools.chain([first], reader):
            if len(row) < 15:
                continue
            tag = row[7] or 'event'
            event = 'postgres_' + re.sub(r'[^a-z0-9]', '_', tag.lower())[:70].strip('_')
            emitir(row[0], row[11] or 'LOG', row[13], event)
    else:
        header = [field.strip().lower() for field in first]
        if 'timestamp' not in header and 'log_time' not in header:
            raise SystemExit('CSV no reconocido: se requiere timestamp o log_time.')
        for row in reader:
            if not row:
                continue
            data = dict(zip(header, row))
            emitir(data.get('timestamp') or data.get('log_time'),
                   data.get('level') or data.get('severity') or data.get('error_severity'),
                   data.get('event_message') or data.get('message', ''),
                   request_id=data.get('request_id'))
