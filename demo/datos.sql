-- Ejecutar después del primer inicio de la aplicación en la base de demostración.
BEGIN;
CREATE TEMP TABLE tarifas_demo (ficha text PRIMARY KEY, precio numeric, origen text, fuente text) ON COMMIT DROP;
INSERT INTO tarifas_demo VALUES
    ('https://aptekaperu.com/papel-para-ecografia-durico-1100-hg/', 270.00, 'APTEKA · catálogo 2026–2027', 'https://aptekaperu.com/wp-content/uploads/2026/10/Revista-Catalogo-2026.pdf'),
    ('https://aptekaperu.com/nuevo-set-implante/', 93.00, 'Estimación por piezas: mosquito 18 + tijera 25 + cubeta 50', 'https://aptekaperu.com/wp-content/uploads/2026/10/Revista-Catalogo-2026.pdf#page=23'),
    ('https://aptekaperu.com/nuevo-set-de-insercion-y-extraccion-de-diu/', 1193.00, 'Estimación por seis piezas: 104 + 159,50 + 120 + 590 + 159,50 + 60', 'https://aptekaperu.com/wp-content/uploads/2026/10/Revista-Catalogo-2026.pdf#page=23'),
    ('https://aptekaperu.com/histerometro-maleable-sims-32cm/', 104.00, 'BAMZE · SIMS 32 cm', 'https://bamze.pe/wp-content/uploads/2026/09/CATALOGO-SET-INSTRUMENTALES-2026.pdf'),
    ('https://aptekaperu.com/pinza-uterina-schroeder/', 159.50, 'BAMZE · Schroeder 25 cm', 'https://bamze.pe/wp-content/uploads/2026/09/CATALOGO-SET-INSTRUMENTALES-2026.pdf'),
    ('https://aptekaperu.com/pinza-aro-foerster-curva-24cm/', 120.00, 'Estimación por Foerster recta de 24 cm', 'https://zrmedic.pe/categorias/instrumental-medico'),
    ('https://aptekaperu.com/tijera-mayo-23cm/', 590.00, 'ZR Medic · Mayo Harrington de 23 cm', 'https://zrmedic.pe/categorias/instrumental-medico'),
    ('https://aptekaperu.com/pinza-mosquito-recta-tijera/', 18.00, 'Calident · mosquito recta 12,5 cm', 'https://calident.pe/tienda/producto/1275-pinza-mosquito-recto-12-5cm-arain'),
    ('https://aptekaperu.com/tijera-recta-14-5cm/', 25.00, 'Icofesa · tijera recta 14,5 cm', 'https://icofesa.com/producto/tijera-quirurgica-recta-14-5-cm-a-r-25578'),
    ('https://aptekaperu.com/cubeta-de-acero-quirurgico-8mm/', 50.00, 'Jampar · cubeta 20 × 10 × 6 cm', 'https://www.jampar.com.pe/c/mobiliario-medico/cubetas-instrumental-acero-quirurgico/'),
    ('https://aptekaperu.com/pinza-de-mathew-20cm/', 159.50, 'Estimación por pinza ginecológica Schroeder; modelo distinto', 'https://bamze.pe/wp-content/uploads/2026/09/CATALOGO-SET-INSTRUMENTALES-2026.pdf'),
    ('https://aptekaperu.com/modelo-anatomico-especializado/', 350.00, 'APTEKA · catálogo 2026–2027', 'https://aptekaperu.com/wp-content/uploads/2026/10/Revista-Catalogo-2026.pdf'),
    ('https://aptekaperu.com/modelo-anatomico-educativo/', 220.00, 'APTEKA · catálogo 2026–2027', 'https://aptekaperu.com/wp-content/uploads/2026/10/Revista-Catalogo-2026.pdf'),
    ('https://aptekaperu.com/modelo-anatomico-basico/', 50.00, 'APTEKA · catálogo 2026–2027', 'https://aptekaperu.com/wp-content/uploads/2026/10/Revista-Catalogo-2026.pdf'),
    ('https://aptekaperu.com/mirena/', 650.00, 'APTEKA · catálogo 2026–2027', 'https://aptekaperu.com/wp-content/uploads/2026/10/Revista-Catalogo-2026.pdf'),
    ('https://aptekaperu.com/equipo-ameu-incl-aspirador-8-canulas/', 750.00, 'APTEKA · catálogo 2026–2027', 'https://aptekaperu.com/wp-content/uploads/2026/10/Revista-Catalogo-2026.pdf'),
    ('https://aptekaperu.com/aspirador-mva-plus/', 450.00, 'APTEKA · catálogo 2026–2027', 'https://aptekaperu.com/wp-content/uploads/2026/10/Revista-Catalogo-2026.pdf'),
    ('https://aptekaperu.com/canula-ipas-sr45678910-y-12/', 50.00, 'APTEKA · catálogo 2026–2027', 'https://aptekaperu.com/wp-content/uploads/2026/10/Revista-Catalogo-2026.pdf'),
    ('https://aptekaperu.com/set-de-dilatadores-denniston/', 400.00, 'APTEKA · catálogo 2026–2027', 'https://aptekaperu.com/wp-content/uploads/2026/10/Revista-Catalogo-2026.pdf'),
    ('https://aptekaperu.com/silicona-lubricante-para-aspirador-mva/', 60.00, 'APTEKA · catálogo 2026–2027', 'https://aptekaperu.com/wp-content/uploads/2026/10/Revista-Catalogo-2026.pdf'),
    ('https://aptekaperu.com/andalan-silverflex-cu380ag/', 200.00, 'APTEKA · catálogo 2026–2027', 'https://aptekaperu.com/wp-content/uploads/2026/10/Revista-Catalogo-2026.pdf'),
    ('https://aptekaperu.com/andalan-copperflex-mini-cu380/', 130.00, 'APTEKA · catálogo 2026–2027', 'https://aptekaperu.com/wp-content/uploads/2026/10/Revista-Catalogo-2026.pdf'),
    ('https://aptekaperu.com/andalan-classic-cu380/', 60.00, 'APTEKA · catálogo 2026–2027', 'https://aptekaperu.com/wp-content/uploads/2026/10/Revista-Catalogo-2026.pdf'),
    ('https://aptekaperu.com/andalan-comfort-mini-cu375/', 130.00, 'APTEKA · catálogo 2026–2027', 'https://aptekaperu.com/wp-content/uploads/2026/10/Revista-Catalogo-2026.pdf'),
    ('https://aptekaperu.com/flexi-t-300-2/', 140.00, 'APTEKA · catálogo 2026–2027', 'https://aptekaperu.com/wp-content/uploads/2026/10/Revista-Catalogo-2026.pdf'),
    ('https://aptekaperu.com/flexi-t-300/', 140.00, 'APTEKA · catálogo 2026–2027', 'https://aptekaperu.com/wp-content/uploads/2026/10/Revista-Catalogo-2026.pdf'),
    ('https://aptekaperu.com/flexi-t-380/', 140.00, 'APTEKA · catálogo 2026–2027', 'https://aptekaperu.com/wp-content/uploads/2026/10/Revista-Catalogo-2026.pdf');
DO $$ BEGIN
    IF (SELECT count(*) FROM producto p JOIN tarifas_demo t ON p.ficha_web=t.ficha) <> 27 THEN
        RAISE EXCEPTION 'Inicia primero la aplicación para importar las 27 fichas.';
    END IF;
END $$;
UPDATE producto p SET precio=t.precio FROM tarifas_demo t WHERE p.ficha_web=t.ficha AND p.precio IS NULL;
CREATE TABLE IF NOT EXISTS carga_demostracion (version text PRIMARY KEY);
CREATE TABLE IF NOT EXISTS referencia_precio (
    ficha text PRIMARY KEY, precio_referencial numeric(10,2) NOT NULL, origen text NOT NULL, fuente text NOT NULL
);
INSERT INTO referencia_precio SELECT * FROM tarifas_demo ON CONFLICT (ficha) DO NOTHING;

DO $$
DECLARE
    articulo record;
    numero int := 0;
    unidades int;
    id_lote bigint;
    id_cliente bigint;
    id_proveedor bigint;
    id_pedido bigint;
    estado_pedido text;
    autor text := 'almacen.demo';
BEGIN
    INSERT INTO carga_demostracion VALUES ('presentacion-v1') ON CONFLICT DO NOTHING;
    IF NOT FOUND THEN RETURN; END IF;

    INSERT INTO proveedor(ruc,razon_social,contacto,correo) VALUES
        ('20900010001','Demo · Distribuidora Horizonte','Lucía Prado','almacen@example.org'),
        ('20900010002','Demo · Suministros del Valle','Marco Salas','logistica@example.org');
    INSERT INTO cliente(ruc,razon_social,contacto,correo) VALUES
        ('20900020001','Demo · Centro Médico Los Cedros','Ana Ríos','compras@example.org'),
        ('20900020002','Demo · Clínica Santa Aurora','Luis Vega','pedidos@example.org');

    -- Cuentas de muestra sin acceso hasta que se les configure una clave válida.
    INSERT INTO usuario(nombre_usuario,nombre_completo,clave_hash,rol) VALUES
        ('almacen.demo','Lucía Prado (demo)','!','ALMACEN'),
        ('ventas.demo','Luis Vega (demo)','!','VENTAS'),
        ('gerencia.demo','Ana Ríos (demo)','!','GERENTE');
    UPDATE usuario SET activo=false WHERE nombre_usuario IN ('almacen.demo','ventas.demo','gerencia.demo');

    FOR articulo IN SELECT p.id,p.precio FROM producto p JOIN tarifas_demo t ON t.ficha=p.ficha_web ORDER BY p.nombre LOOP
        numero := numero+1;
        unidades := CASE WHEN numero=1 THEN 7 ELSE 15+numero END;
        SELECT id INTO STRICT id_proveedor FROM proveedor WHERE ruc=CASE WHEN numero%2=0 THEN '20900010002' ELSE '20900010001' END;
        SELECT id INTO STRICT id_cliente FROM cliente WHERE ruc=CASE WHEN numero%2=0 THEN '20900020002' ELSE '20900020001' END;
        INSERT INTO lote(producto_id,proveedor_id,codigo_lote,fecha_vencimiento,cantidad_ingresada,stock_actual,fecha_registro)
            VALUES (articulo.id,id_proveedor,'DEMO-'||lpad(numero::text,3,'0'),
                current_date+CASE WHEN numero<=3 THEN numero*12 ELSE 365+numero END,
                unidades,unidades,current_date-10) RETURNING id INTO id_lote;
        INSERT INTO movimiento_inventario(lote_id,tipo,cantidad,referencia,registrado_por,fecha_registro)
            VALUES(id_lote,'ENTRADA',unidades,'DEMO-RECEPCION-'||numero,autor,current_date-10);
        IF numero=1 THEN
            UPDATE producto SET stock_minimo=8 WHERE id=articulo.id AND stock_minimo=0;
        END IF;
        IF numero<=4 THEN
            estado_pedido := (ARRAY['DESPACHADO','PREPARADO','PENDIENTE','CANCELADO'])[numero];
            INSERT INTO pedido(cliente_id,total,estado,observacion,registrado_por,fecha_registro,fecha_despacho)
                VALUES(id_cliente,articulo.precio*3,estado_pedido,'Pedido de demostración','ventas.demo',current_date-5,
                       CASE WHEN numero=1 THEN current_date-3 END) RETURNING id INTO id_pedido;
            INSERT INTO detalle_pedido(pedido_id,producto_id,cantidad,precio_unitario,subtotal)
                VALUES(id_pedido,articulo.id,3,articulo.precio,articulo.precio*3);
        END IF;
        IF numero=1 THEN
            INSERT INTO pedido_lote(pedido_id,lote_id,producto_id,cantidad) VALUES(id_pedido,id_lote,articulo.id,3);
            INSERT INTO movimiento_inventario(lote_id,tipo,cantidad,referencia,registrado_por,fecha_registro)
                VALUES(id_lote,'SALIDA',3,'PEDIDO-'||id_pedido,autor,current_date-3);
            INSERT INTO incidencia(pedido_id,lote_id,tipo,cantidad,descripcion,estado,registrado_por,resuelto_por,fecha_registro,fecha_resolucion)
                VALUES(id_pedido,id_lote,'DEVOLUCION',1,'Demo · Unidad devuelta sin abrir','ACEPTADA','ventas.demo',autor,current_date-2,current_date-1);
            INSERT INTO movimiento_inventario(lote_id,tipo,cantidad,referencia,registrado_por,fecha_registro)
                VALUES(id_lote,'DEVOLUCION',1,'PEDIDO-'||id_pedido,autor,current_date-1);
            UPDATE lote SET stock_actual=unidades-3+1 WHERE id=id_lote;
        ELSIF numero=2 THEN
            INSERT INTO incidencia(lote_id,tipo,cantidad,descripcion,registrado_por)
                VALUES(id_lote,'INCIDENCIA',1,'Demo · Etiqueta exterior pendiente de revisión',autor);
        END IF;
    END LOOP;
END $$;
COMMIT;
