-- ============================================================
-- Órbita — seed social (demonstração)
-- Pré-requisito: os usuários ana/bruno/carla/diego já existem
-- (criados via /api/auth/registrar, com hash de senha real).
--
-- Cria: amizades aceitas, 2 reservas confirmadas (amigos "viajando"),
-- um post de plano com participantes, e imagens stock nos posts.
-- Idempotente (NOT EXISTS). Re-executável.
-- ============================================================
SET DEFINE OFF;

-- ---------- Imagens (stock Unsplash) nos posts existentes ----------
UPDATE POST SET imagem_url='https://images.unsplash.com/photo-1614728263952-84ea256f9679?auto=format&fit=crop&w=1000&q=70'
 WHERE titulo='Tripulação científica para a colônia de Marte';
UPDATE POST SET imagem_url='https://images.unsplash.com/photo-1517976487492-5750f3195933?auto=format&fit=crop&w=1000&q=70'
 WHERE titulo='Equipe de manutenção para a Estação Órbita Baixa';
UPDATE POST SET imagem_url='https://images.unsplash.com/photo-1446776811953-b23d57bd21aa?auto=format&fit=crop&w=1000&q=70'
 WHERE titulo='Turismo orbital bate recorde em 2026';
UPDATE POST SET imagem_url='https://images.unsplash.com/photo-1419242902214-272b3f66ee7a?auto=format&fit=crop&w=1000&q=70'
 WHERE titulo='Chuva de meteoros Perseidas atinge o pico em agosto';

-- ---------- Amizades (Ana <-> Bruno, Carla, Diego), aceitas ----------
INSERT INTO AMIZADE (id_usuario, id_amigo, status)
SELECT a.id_usuario, f.id_usuario, 'ACEITO'
FROM USUARIO a
JOIN USUARIO f ON f.email IN ('bruno@orbita.app','carla@orbita.app','diego@orbita.app')
WHERE a.email='ana@orbita.app'
AND NOT EXISTS (SELECT 1 FROM AMIZADE x WHERE x.id_usuario=a.id_usuario AND x.id_amigo=f.id_usuario);

-- ---------- Reservas confirmadas: Bruno (Lua) e Carla (Marte) "viajando" ----------
INSERT INTO RESERVA (id_viagem, id_usuario, status)
SELECT v.id_viagem, u.id_usuario, 'CONFIRMADA'
FROM USUARIO u, VIAGEM v JOIN CORPO_CELESTE c ON c.id_corpo=v.id_corpo
WHERE u.email='bruno@orbita.app' AND c.nome='Lua' AND ROWNUM=1
AND NOT EXISTS (SELECT 1 FROM RESERVA r WHERE r.id_usuario=u.id_usuario);

INSERT INTO RESERVA (id_viagem, id_usuario, status)
SELECT v.id_viagem, u.id_usuario, 'CONFIRMADA'
FROM USUARIO u, VIAGEM v JOIN CORPO_CELESTE c ON c.id_corpo=v.id_corpo
WHERE u.email='carla@orbita.app' AND c.nome='Marte' AND ROWNUM=1
AND NOT EXISTS (SELECT 1 FROM RESERVA r WHERE r.id_usuario=u.id_usuario);

-- ---------- Post de plano (autor Bruno) apontando para a viagem à Lua ----------
INSERT INTO POST (tipo, titulo, texto, id_autor, id_corpo, imagem_url)
SELECT 'PLANO',
       'Tripulação pra Lua — bora? 🌙',
       'Bruno e Carla já confirmaram presença. Faltam vocês para completar a tripulação!',
       u.id_usuario,
       (SELECT id_corpo FROM CORPO_CELESTE WHERE nome='Lua' AND ROWNUM=1),
       'https://images.unsplash.com/photo-1532693322450-2cb5c511067d?auto=format&fit=crop&w=1000&q=70'
FROM USUARIO u WHERE u.email='bruno@orbita.app'
AND NOT EXISTS (SELECT 1 FROM POST WHERE titulo='Tripulação pra Lua — bora? 🌙');

INSERT INTO POST_PLANO (id_post, id_viagem, status)
SELECT p.id_post,
       (SELECT v.id_viagem FROM VIAGEM v JOIN CORPO_CELESTE c ON c.id_corpo=v.id_corpo WHERE c.nome='Lua' AND ROWNUM=1),
       'ABERTO'
FROM POST p WHERE p.titulo='Tripulação pra Lua — bora? 🌙'
AND NOT EXISTS (SELECT 1 FROM POST_PLANO pp WHERE pp.id_post=p.id_post);

-- Participantes do plano (envolvidos): Bruno (organizador) e Carla
INSERT INTO PLANO_PARTICIPANTE (id_post, id_usuario, papel)
SELECT p.id_post, u.id_usuario,
       CASE WHEN u.email='bruno@orbita.app' THEN 'ORGANIZADOR' ELSE 'PARTICIPANTE' END
FROM POST p, USUARIO u
WHERE p.titulo='Tripulação pra Lua — bora? 🌙'
AND u.email IN ('bruno@orbita.app','carla@orbita.app')
AND NOT EXISTS (SELECT 1 FROM PLANO_PARTICIPANTE x WHERE x.id_post=p.id_post AND x.id_usuario=u.id_usuario);

COMMIT;
