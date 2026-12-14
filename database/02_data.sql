-- =============================================================
-- TexAssist - Datos simulados representativos (sin conexion a sistemas reales)
-- Idempotente (INSERT IGNORE). Clave de todos los usuarios demo: Demo2026!
-- =============================================================

INSERT IGNORE INTO areas (id, codigo, nombre, orden) VALUES
(1,'TEJ','Tejeduría',1),
(2,'TIN','Tintorería',2),
(3,'COR','Corte',3),
(4,'COS','Costura',4),
(5,'ACA','Acabado',5),
(6,'EMP','Empaque',6);

INSERT IGNORE INTO usuarios (id, username, password_hash, nombre_completo, rol, area_id, activo, intentos_fallidos) VALUES
(1,'operario.tin','$2a$10$mQyJjVgi6CgC7mq1jjo4yebDd8XCgcl9eY.K9j8GPOI.GQ5bHMINW','Luis Quispe Ramos','OPERARIO',2,TRUE,0),
(2,'operario.cos','$2a$10$mQyJjVgi6CgC7mq1jjo4yebDd8XCgcl9eY.K9j8GPOI.GQ5bHMINW','Rosa Huamán Pérez','OPERARIO',4,TRUE,0),
(3,'supervisor.tin','$2a$10$mQyJjVgi6CgC7mq1jjo4yebDd8XCgcl9eY.K9j8GPOI.GQ5bHMINW','Carlos Mendoza Ríos','SUPERVISOR',2,TRUE,0),
(4,'supervisor.cos','$2a$10$mQyJjVgi6CgC7mq1jjo4yebDd8XCgcl9eY.K9j8GPOI.GQ5bHMINW','Ana Torres Vega','SUPERVISOR',4,TRUE,0),
(5,'planeamiento','$2a$10$mQyJjVgi6CgC7mq1jjo4yebDd8XCgcl9eY.K9j8GPOI.GQ5bHMINW','María Salazar Castillo','PLANEAMIENTO',NULL,TRUE,0),
(6,'operario.tej','$2a$10$mQyJjVgi6CgC7mq1jjo4yebDd8XCgcl9eY.K9j8GPOI.GQ5bHMINW','Martín Quispe Huamán','OPERARIO',1,TRUE,0),
(7,'operario.cor','$2a$10$mQyJjVgi6CgC7mq1jjo4yebDd8XCgcl9eY.K9j8GPOI.GQ5bHMINW','Diana Flores Ccahua','OPERARIO',3,TRUE,0),
(8,'operario.aca','$2a$10$mQyJjVgi6CgC7mq1jjo4yebDd8XCgcl9eY.K9j8GPOI.GQ5bHMINW','Raúl Soto Matta','OPERARIO',5,TRUE,0),
(9,'operario.emp','$2a$10$mQyJjVgi6CgC7mq1jjo4yebDd8XCgcl9eY.K9j8GPOI.GQ5bHMINW','Carmen Tasayco Ramos','OPERARIO',6,TRUE,0),
(10,'supervisor.tej','$2a$10$mQyJjVgi6CgC7mq1jjo4yebDd8XCgcl9eY.K9j8GPOI.GQ5bHMINW','Jorge Paredes Lima','SUPERVISOR',1,TRUE,0),
(11,'supervisor.cor','$2a$10$mQyJjVgi6CgC7mq1jjo4yebDd8XCgcl9eY.K9j8GPOI.GQ5bHMINW','Elena Rojas Campos','SUPERVISOR',3,TRUE,0),
(12,'supervisor.aca','$2a$10$mQyJjVgi6CgC7mq1jjo4yebDd8XCgcl9eY.K9j8GPOI.GQ5bHMINW','Pedro Castillo Núñez','SUPERVISOR',5,TRUE,0),
(13,'supervisor.emp','$2a$10$mQyJjVgi6CgC7mq1jjo4yebDd8XCgcl9eY.K9j8GPOI.GQ5bHMINW','Lucía Fernández Soto','SUPERVISOR',6,TRUE,0);

INSERT IGNORE INTO procedimientos (id, codigo, titulo, area_id, categoria, pasos, palabras_clave, version, fecha_vigencia, fuente, rol_minimo) VALUES
(1,'POE-TIN-003','Desviación de la curva de teñido (temperatura)',2,'DESVIACION_PROCESO','Compara en el panel de la máquina la temperatura real con la curva programada.
Si la diferencia es menor a 3 °C, anota la lectura en la hoja de control y vuelve a revisar cada 5 minutos.
Si la diferencia es mayor a 3 °C o dura más de 10 minutos, NO cambies la receta ni los químicos.
Avisa de inmediato al Supervisor de Tintorería del turno (ver responsable).
Pon la máquina en espera (HOLD) solo si el supervisor lo autoriza.
Registra la incidencia con número de máquina, lote y hora.','curva temperatura desviacion desvia teñido tenido tintoreria grados calienta enfria sube baja termometro maquina barca jet','2.1','2026-11-01','Manual de Procedimientos Operativos','OPERARIO'),
(2,'POE-TIN-005','Dosificación de colorantes y auxiliares químicos',2,'PROCESO','Verifica que la receta impresa coincida con el lote y el color del pedido.
Pesa cada colorante en la balanza calibrada y registra el peso real.
Agrega los auxiliares en el orden y minuto que indica la curva.
Nunca mezcles productos fuera del tanque de preparación.
Firma la hoja de dosificación y entrégala al supervisor.','dosificacion colorante quimico auxiliar receta pesar balanza agregar tinte sal soda','1.4','2026-09-15','Manual de Procedimientos Operativos','OPERARIO'),
(3,'POE-TIN-008','Reproceso de lote con tono fuera de estándar',2,'CALIDAD','Revisa el reporte del espectrofotómetro (DE mayor a 1.0 = fuera de estándar).
Clasifica la desviación: tono, intensidad o igualación.
Define con Calidad si corresponde re-teñido, corrección o desteñido.
Autoriza por escrito el reproceso y registra el costo estimado.
Informa a Planeamiento el impacto en la fecha de entrega.','reproceso tono color fuera estandar matiz diferencia lote rechazado reteñir espectrofotometro igualacion','3.0','2026-10-20','Manual de Procedimientos Operativos','SUPERVISOR'),
(4,'POE-TIN-010','Manipulación segura de productos químicos',2,'SEGURIDAD','Usa siempre guantes de nitrilo, lentes y mandil antes de manipular químicos.
Consulta la hoja de seguridad (MSDS) del producto.
Si hay derrame, aísla la zona y usa el kit antiderrames.
Si hay contacto con la piel u ojos, lava con abundante agua 15 minutos y avisa a Seguridad.','quimico seguridad derrame guantes epp msds piel ojos contacto toxico acido soda','2.0','2026-08-01','Manual de Procedimientos Operativos','OPERARIO'),
(5,'POE-TEJ-002','Rotura frecuente de hilos en telar circular',1,'FALLA_MAQUINA','Detén el avance desde el pulsador de pausa del telar.
Revisa la tensión del hilo en los alimentadores.
Verifica que el cono no esté húmedo ni enredado.
Si se rompen más de 5 hilos por hora, avisa al técnico de mantenimiento.
Anota las roturas en la hoja de control del telar.','rotura hilo hilos telar circular tension cono alimentador se rompe tejeduria tejido','1.2','2026-07-10','Manual de Procedimientos Operativos','OPERARIO'),
(6,'POE-TEJ-004','Cambio de lote de hilo',1,'MATERIAL','Confirma en la orden el código y lote del hilo nuevo.
No mezcles conos de lotes distintos en un mismo telar.
Marca la tela con cinta de color en el punto de cambio.
Registra el cambio de lote en el sistema de tejeduría.','cambio lote hilo cono material mezclar tejeduria','1.0','2026-06-01','Manual de Procedimientos Operativos','OPERARIO'),
(7,'POE-COR-001','Tendido y corte de tela según ficha técnica',3,'PROCESO','Revisa la ficha técnica: modelo, tallas y número de capas.
Deja reposar la tela 24 horas antes del tendido (tela de punto).
Tiende sin estirar la tela y alinea los orillos.
Coloca el trazo y verifica medidas antes de cortar.
Etiqueta los paquetes de piezas por talla y número de bulto.','tendido corte cortar tela ficha tecnica capas trazo tallas paquete bulto molde','2.0','2026-09-01','Manual de Procedimientos Operativos','OPERARIO'),
(8,'POE-COR-006','Afilado y cambio de cuchilla de cortadora',3,'FALLA_MAQUINA','Apaga la cortadora y desconecta la energía (bloqueo y etiquetado).
Usa guantes anticorte.
Cambia o afila la cuchilla según el manual del fabricante.
Prueba el corte en un retazo antes de continuar.','cuchilla cortadora afilar cambiar corte no corta desafilada maquina','1.3','2026-05-20','Manual de Procedimientos Operativos','OPERARIO'),
(9,'POE-COS-002','Rotura de aguja o salto de puntada en máquina de coser',4,'FALLA_MAQUINA','Detén la máquina y apártala con cuidado de la línea.
Recoge TODOS los fragmentos de la aguja rota y entrégalos al supervisor (control de metales).
Cambia la aguja por una del número indicado en la ficha.
Si la máquina sigue saltando puntadas, avisa al mecánico de costura.
Revisa las últimas prendas cosidas por si tienen defecto.','aguja rota rompio salto puntada maquina coser costura hilo enreda mecanico remalladora recubridora','2.2','2026-10-05','Manual de Procedimientos Operativos','OPERARIO'),
(10,'POE-COS-005','Control de calidad en línea: medidas de prenda',4,'CALIDAD','Mide 5 prendas por paquete con la cinta métrica.
Compara con la tabla de medidas y tolerancias (±1 cm).
Si hay 2 o más prendas fuera de tolerancia, separa el paquete.
Avisa al inspector de calidad de costura.','medidas prenda calidad tolerancia cinta metrica fuera de medida defecto costura inspeccion','1.5','2026-09-10','Manual de Procedimientos Operativos','OPERARIO'),
(11,'POE-COS-009','Rebalanceo de línea de costura',4,'PROCESO','Identifica el cuello de botella con el reporte de producción por hora.
Reasigna operaciones según la habilidad de cada operario.
Ajusta la meta por hora y comunícala a la línea.
Registra el cambio y su efecto en la eficiencia.','rebalanceo linea costura eficiencia cuello de botella meta produccion reasignar operarios','1.1','2026-11-15','Manual de Procedimientos Operativos','SUPERVISOR'),
(12,'POE-ACA-001','Vaporizado y planchado de prendas',5,'PROCESO','Verifica la temperatura de la plancha según el tipo de tela de la ficha.
Vaporiza sin aplastar costuras ni estampados.
Deja enfriar la prenda antes de doblarla.','plancha planchado vapor vaporizado acabado temperatura doblar arrugas','1.0','2026-07-01','Manual de Procedimientos Operativos','OPERARIO'),
(13,'POE-ACA-004','Detección de manchas y prendas de segunda',5,'CALIDAD','Revisa cada prenda con buena luz, por ambos lados.
Si hay mancha, intenta el quitamanchas aprobado (nunca solventes no autorizados).
Si la mancha no sale, clasifica la prenda como segunda y regístrala.','mancha manchas sucia segunda defecto acabado revisar prenda quitamanchas','1.2','2026-08-15','Manual de Procedimientos Operativos','OPERARIO'),
(14,'POE-EMP-002','Empaque y etiquetado por pedido de exportación',6,'PROCESO','Verifica que la etiqueta, el código de barras y la talla coincidan con el pedido.
Dobla y embolsa según el estándar del cliente.
Arma las cajas con el surtido de tallas indicado (packing list).
Rotula cada caja con número de pedido y número de caja.','empaque empacar etiqueta etiquetado caja bolsa codigo barras packing list exportacion surtido','2.0','2026-10-01','Manual de Procedimientos Operativos','OPERARIO'),
(15,'POE-EMP-003','Verificación de cantidades antes del despacho',6,'CALIDAD','Cuenta las cajas y compara con el packing list.
Pesa una muestra de cajas y compara con el peso teórico.
Si falta o sobra mercadería, no cierres el despacho: avisa al supervisor.','despacho cantidades contar cajas faltante sobrante peso verificar envio','1.1','2026-10-01','Manual de Procedimientos Operativos','OPERARIO'),
(16,'POE-GEN-001','Cómo reportar una incidencia en planta',NULL,'GENERAL','Describe qué pasó, en qué máquina o área y a qué hora.
Indica el número de pedido o lote si lo conoces.
Reporta desde el asistente o directamente al responsable de la matriz.
El supervisor confirma y decide las acciones: no hagas cambios críticos por tu cuenta.','reportar incidencia problema avisar comunicar falla reporte incidente','1.0','2026-06-01','Manual de Procedimientos Operativos','OPERARIO'),
(17,'POE-GEN-003','Actuación ante accidente o lesión',NULL,'SEGURIDAD','Pon a la persona fuera de peligro sin arriesgarte.
Llama a Tópico (anexo 111) y a Seguridad (anexo 250).
No muevas a la persona si hay golpe fuerte en cabeza o espalda.
Registra el accidente con Seguridad y Salud en el Trabajo.','accidente lesion herida corte golpe sangre topico emergencia primeros auxilios seguridad','2.0','2026-05-01','Manual de Procedimientos Operativos','OPERARIO'),
(18,'POE-GEN-005','Parada de emergencia de máquina',NULL,'SEGURIDAD','Usa el botón de parada de emergencia SOLO si hay riesgo para personas o incendio.
Si no hay riesgo para personas, avisa al supervisor: él decide la parada.
Después de una parada de emergencia, no reinicies la máquina sin autorización del técnico.','parada emergencia boton apagar detener maquina incendio humo fuego','1.3','2026-05-01','Manual de Procedimientos Operativos','OPERARIO'),
(19,'POE-PLA-001','Reprogramación de fecha de entrega de pedido',NULL,'PLANEAMIENTO','Revisa el avance real por etapa y la capacidad disponible.
Evalúa horas extra o reasignación de líneas antes de mover la fecha.
Si la fecha cambia, coordina con Comercial y registra la nueva fecha comprometida.
Comunica el cambio a los supervisores de las áreas afectadas.','reprogramar fecha entrega pedido atraso retraso capacidad horas extra planeamiento cliente','1.0','2026-11-20','Manual de Procedimientos Operativos','PLANEAMIENTO'),
(20,'POE-TEJ-007','Liberación de tela cruda con defectos de tejido',1,'CALIDAD','Revisa en la mesa de inspección el rollo observado y cuenta los defectos cada 10 metros.
Hasta 3 defectos menores por 10 metros: libera el rollo y anótalo en el reporte de calidad.
Con más defectos o con huecos, retén el rollo y decide si se reteje o pasa como segunda.
Si el defecto se repite en el mismo telar, detén ese telar y solicita revisión al mecánico.
Registra la decisión con número de rollo, telar y pedido.','liberar liberacion tela cruda rollo defecto defectos tejido inspeccion retener segunda huecos telar decision supervisor','1.0','2026-10-15','Manual de Procedimientos Operativos','SUPERVISOR'),
(21,'POE-COR-008','Aprobación del trazo y consumo de tela',3,'PROCESO','Compara el consumo del trazo con el consumo estándar de la ficha técnica.
Si el consumo supera el estándar en más de 3 %, no apruebes el corte: pide reoptimizar el trazo.
Verifica que el tendido tenga la cantidad de capas y el sentido de tela correctos.
Aprueba el corte firmando la orden; sin tu firma no se corta.
Registra el consumo real para el control de mermas.','aprobar aprobacion trazo consumo tela merma eficiencia tendido capas firma orden corte supervisor','1.0','2026-10-01','Manual de Procedimientos Operativos','SUPERVISOR'),
(22,'POE-ACA-006','Decisión sobre prendas de segunda y reproceso',5,'CALIDAD','Revisa las prendas separadas por el inspector y clasifícalas por tipo de defecto.
Si el defecto se puede corregir (mancha leve, hilo suelto), envía a reproceso.
Si no se puede corregir, márcala como segunda y descuéntala del pedido.
Si las segundas superan el 2 % del pedido, avisa a Planeamiento por el riesgo de faltante.
Registra cantidades por tipo de defecto en el reporte de calidad.','prendas segunda reproceso decision clasificar defecto porcentaje faltante calidad acabado supervisor','1.0','2026-09-20','Manual de Procedimientos Operativos','SUPERVISOR'),
(23,'POE-EMP-005','Autorización de despacho de pedido',6,'PROCESO','Verifica que el packing list coincida con las cajas contadas y pesadas.
Confirma que el etiquetado corresponda al cliente y destino del pedido.
Si falta mercadería, no autorices el despacho parcial sin aprobación de Planeamiento.
Firma la guía de despacho y entrega la documentación a almacén.
Registra la hora de salida del pedido.','autorizar autorizacion despacho pedido packing list guia firma salida parcial empaque supervisor','1.0','2026-10-10','Manual de Procedimientos Operativos','SUPERVISOR');

INSERT IGNORE INTO pedidos (id, codigo, cliente, producto, cantidad, fecha_entrega, prioridad, fuente, actualizado_en) VALUES
(1,'9090','Patagonia Outdoor Inc.','Polo pima jersey 30/1 manga corta',4800,'2026-12-15','ALTA','MES simulado - Control de Piso','2026-12-14 09:30:00'),
(2,'9091','North Trail Co.','Polera french terry con capucha',2500,'2026-12-28','MEDIA','MES simulado - Control de Piso','2026-12-14 09:30:00'),
(3,'9092','Lacoste Andina S.A.','Polo piqué cuello tejido',3000,'2026-12-18','ALTA','MES simulado - Control de Piso','2026-12-14 09:30:00'),
(4,'9093','Basics Europe GmbH','Camiseta algodón orgánico',6000,'2027-01-10','MEDIA','MES simulado - Control de Piso','2026-12-14 09:30:00'),
(5,'9094','Kids Planet LLC','Body bebé algodón pima',8000,'2026-12-22','ALTA','MES simulado - Control de Piso','2026-12-14 09:30:00'),
(6,'9095','Urban Wear SAC','Jogger rib algodón',1500,'2026-12-16','MEDIA','MES simulado - Control de Piso','2026-12-14 09:30:00'),
(7,'9096','Patagonia Outdoor Inc.','Camiseta térmica manga larga',2200,'2027-01-15','BAJA','MES simulado - Control de Piso','2026-12-14 09:30:00'),
(8,'9097','Sport Life Chile','Short deportivo dry-fit',3500,'2026-12-20','MEDIA','MES simulado - Control de Piso','2026-12-14 09:30:00'),
(9,'9098','Basics Europe GmbH','Polo cuello V tangüis',5000,'2026-12-19','ALTA','MES simulado - Control de Piso','2026-12-14 09:30:00'),
(10,'9099','Kids Planet LLC','Pijama infantil interlock',1800,'2026-12-12','MEDIA','MES simulado - Control de Piso','2026-12-14 09:30:00');

INSERT IGNORE INTO pedido_etapas (id, pedido_id, area_id, avance, estado) VALUES
(1,1,1,100,'COMPLETADO'),
(2,1,2,100,'COMPLETADO'),
(3,1,3,40,'EN_PROCESO'),
(4,1,4,0,'PENDIENTE'),
(5,1,5,0,'PENDIENTE'),
(6,1,6,0,'PENDIENTE'),
(7,2,1,100,'COMPLETADO'),
(8,2,2,65,'EN_PROCESO'),
(9,2,3,0,'PENDIENTE'),
(10,2,4,0,'PENDIENTE'),
(11,2,5,0,'PENDIENTE'),
(12,2,6,0,'PENDIENTE'),
(13,3,1,100,'COMPLETADO'),
(14,3,2,100,'COMPLETADO'),
(15,3,3,100,'COMPLETADO'),
(16,3,4,70,'EN_PROCESO'),
(17,3,5,0,'PENDIENTE'),
(18,3,6,0,'PENDIENTE'),
(19,4,1,30,'EN_PROCESO'),
(20,4,2,0,'PENDIENTE'),
(21,4,3,0,'PENDIENTE'),
(22,4,4,0,'PENDIENTE'),
(23,4,5,0,'PENDIENTE'),
(24,4,6,0,'PENDIENTE'),
(25,5,1,100,'COMPLETADO'),
(26,5,2,100,'COMPLETADO'),
(27,5,3,100,'COMPLETADO'),
(28,5,4,100,'COMPLETADO'),
(29,5,5,55,'EN_PROCESO'),
(30,5,6,0,'PENDIENTE'),
(31,6,1,100,'COMPLETADO'),
(32,6,2,100,'COMPLETADO'),
(33,6,3,100,'COMPLETADO'),
(34,6,4,100,'COMPLETADO'),
(35,6,5,100,'COMPLETADO'),
(36,6,6,80,'EN_PROCESO'),
(37,7,1,10,'EN_PROCESO'),
(38,7,2,0,'PENDIENTE'),
(39,7,3,0,'PENDIENTE'),
(40,7,4,0,'PENDIENTE'),
(41,7,5,0,'PENDIENTE'),
(42,7,6,0,'PENDIENTE'),
(43,8,1,100,'COMPLETADO'),
(44,8,2,100,'COMPLETADO'),
(45,8,3,100,'COMPLETADO'),
(46,8,4,15,'EN_PROCESO'),
(47,8,5,0,'PENDIENTE'),
(48,8,6,0,'PENDIENTE'),
(49,9,1,100,'COMPLETADO'),
(50,9,2,100,'COMPLETADO'),
(51,9,3,90,'EN_PROCESO'),
(52,9,4,0,'PENDIENTE'),
(53,9,5,0,'PENDIENTE'),
(54,9,6,0,'PENDIENTE'),
(55,10,1,100,'COMPLETADO'),
(56,10,2,100,'COMPLETADO'),
(57,10,3,100,'COMPLETADO'),
(58,10,4,100,'COMPLETADO'),
(59,10,5,100,'COMPLETADO'),
(60,10,6,100,'COMPLETADO');

INSERT IGNORE INTO matriz_responsables (id, area_id, tipo_incidencia, cargo, nombre, contacto, turno, escalamiento, version, fecha_vigencia) VALUES
(1,1,'DESVIACION_PROCESO','Supervisor de Tejeduría','Jorge Paredes Lima','Anexo 210 / Radio canal 1','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(2,1,'FALLA_MAQUINA','Técnico de mantenimiento - Tejeduría','Raúl Gómez (Mant. Tejeduría)','Anexo 211 / Radio canal 8','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(3,1,'CALIDAD','Inspector de calidad - Tejeduría','Sonia Vargas','Anexo 212','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(4,1,'MATERIAL','Analista de materiales (Planeamiento)','María Salazar Castillo','Anexo 230','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(5,1,'SEGURIDAD','Jefe de Seguridad y Salud en el Trabajo','Roberto Aguirre Paz','Anexo 250 / Emergencias 111','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(6,1,'CONSULTA_GENERAL','Supervisor de Tejeduría','Jorge Paredes Lima','Anexo 210 / Radio canal 1','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(7,2,'DESVIACION_PROCESO','Supervisor de Tintorería','Carlos Mendoza Ríos','Anexo 220 / Radio canal 2','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(8,2,'FALLA_MAQUINA','Técnico de mantenimiento - Tintorería','Iván Flores (Mant. Tintorería)','Anexo 221 / Radio canal 8','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(9,2,'CALIDAD','Inspector de calidad - Tintorería','Diana Prado (Laboratorio de color)','Anexo 222','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(10,2,'MATERIAL','Analista de materiales (Planeamiento)','María Salazar Castillo','Anexo 230','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(11,2,'SEGURIDAD','Jefe de Seguridad y Salud en el Trabajo','Roberto Aguirre Paz','Anexo 250 / Emergencias 111','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(12,2,'CONSULTA_GENERAL','Supervisor de Tintorería','Carlos Mendoza Ríos','Anexo 220 / Radio canal 2','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(13,3,'DESVIACION_PROCESO','Supervisor de Corte','Elena Rojas Campos','Anexo 230 / Radio canal 3','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(14,3,'FALLA_MAQUINA','Técnico de mantenimiento - Corte','Óscar Medina (Mant. Corte)','Anexo 231 / Radio canal 8','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(15,3,'CALIDAD','Inspector de calidad - Corte','Sonia Vargas','Anexo 232','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(16,3,'MATERIAL','Analista de materiales (Planeamiento)','María Salazar Castillo','Anexo 230','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(17,3,'SEGURIDAD','Jefe de Seguridad y Salud en el Trabajo','Roberto Aguirre Paz','Anexo 250 / Emergencias 111','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(18,3,'CONSULTA_GENERAL','Supervisor de Corte','Elena Rojas Campos','Anexo 230 / Radio canal 3','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(19,4,'DESVIACION_PROCESO','Supervisor de Costura','Ana Torres Vega','Anexo 240 / Radio canal 4','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(20,4,'FALLA_MAQUINA','Técnico de mantenimiento - Costura','Javier Ccori (Mecánico Costura)','Anexo 241 / Radio canal 8','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(21,4,'CALIDAD','Inspector de calidad - Costura','Kelly Rivas','Anexo 242','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(22,4,'MATERIAL','Analista de materiales (Planeamiento)','María Salazar Castillo','Anexo 230','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(23,4,'SEGURIDAD','Jefe de Seguridad y Salud en el Trabajo','Roberto Aguirre Paz','Anexo 250 / Emergencias 111','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(24,4,'CONSULTA_GENERAL','Supervisor de Costura','Ana Torres Vega','Anexo 240 / Radio canal 4','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(25,5,'DESVIACION_PROCESO','Supervisor de Acabado','Pedro Castillo Núñez','Anexo 250 / Radio canal 5','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(26,5,'FALLA_MAQUINA','Técnico de mantenimiento - Acabado','Iván Flores (Mant. Acabado)','Anexo 251 / Radio canal 8','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(27,5,'CALIDAD','Inspector de calidad - Acabado','Kelly Rivas','Anexo 252','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(28,5,'MATERIAL','Analista de materiales (Planeamiento)','María Salazar Castillo','Anexo 230','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(29,5,'SEGURIDAD','Jefe de Seguridad y Salud en el Trabajo','Roberto Aguirre Paz','Anexo 250 / Emergencias 111','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(30,5,'CONSULTA_GENERAL','Supervisor de Acabado','Pedro Castillo Núñez','Anexo 250 / Radio canal 5','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(31,6,'DESVIACION_PROCESO','Supervisor de Empaque','Lucía Fernández Soto','Anexo 260 / Radio canal 6','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(32,6,'FALLA_MAQUINA','Técnico de mantenimiento - Empaque','Óscar Medina (Mant. Empaque)','Anexo 261 / Radio canal 8','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(33,6,'CALIDAD','Inspector de calidad - Empaque','Mario Chávez','Anexo 262','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(34,6,'MATERIAL','Analista de materiales (Planeamiento)','María Salazar Castillo','Anexo 230','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(35,6,'SEGURIDAD','Jefe de Seguridad y Salud en el Trabajo','Roberto Aguirre Paz','Anexo 250 / Emergencias 111','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10'),
(36,6,'CONSULTA_GENERAL','Supervisor de Empaque','Lucía Fernández Soto','Anexo 260 / Radio canal 6','Turno A 06:00-14:00 / Turno B 14:00-22:00','Jefe de Producción - Anexo 200','1.3','2026-11-10');

INSERT IGNORE INTO incidencias (id, codigo, area_id, tipo, descripcion, pedido_codigo, reportado_por, responsable_id, estado, creada_en, atendida_por, atendida_en, observacion) VALUES
(1,'INC-20261214-001',2,'DESVIACION_PROCESO','Máquina jet 4: temperatura 5 °C por debajo de la curva en el minuto 40.','9091',1,7,'REPORTADA','2026-12-14 08:15:00',NULL,NULL,NULL),
(2,'INC-20261213-004',4,'FALLA_MAQUINA','Remalladora 12 salta puntadas después del cambio de aguja.','9092',2,20,'CERRADA','2026-12-13 15:40:00',4,'2026-12-13 16:20:00','Mecánico ajustó la sincronización del garfio.');

INSERT IGNORE INTO consultas (id, usuario_id, pregunta, intencion, respondida, confianza, fuente, derivada_a, modo, creada_en) VALUES
(1,1,'¿Qué hago si la curva de temperatura baja en la jet?','PROCEDIMIENTO',TRUE,0.62,'POE-TIN-003 v2.1',NULL,'IA','2026-12-14 08:10:00'),
(2,2,'¿Dónde está el pedido 9092?','PEDIDO',TRUE,1.0,'MES simulado - Control de Piso',NULL,'IA','2026-12-14 08:30:00'),
(3,1,'¿Cuál es la presión correcta del compresor de aire?','PROCEDIMIENTO',FALSE,0.05,NULL,'Supervisor de Tintorería - Carlos Mendoza Ríos','IA','2026-12-14 08:50:00'),
(4,2,'¿Cada cuánto se lubrica la remalladora?','PROCEDIMIENTO',FALSE,0.11,NULL,'Supervisor de Costura - Ana Torres Vega','IA','2026-12-14 09:05:00');
