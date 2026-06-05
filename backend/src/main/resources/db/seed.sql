-- ============================================================
-- Órbita — dados de exemplo (catálogo + feed do sistema)
-- Rode depois do ddl.sql:  @src/main/resources/db/seed.sql
--
-- Este script popula apenas dados NÃO sensíveis:
--  - categorias, corpos celestes, companhias, viagens;
--  - posts do sistema (notícias e missões).
-- Usuários, credenciais (com criptografia) e planos são criados
-- pela aplicação (opção "Popular dados de demonstração" no menu),
-- pois senha vira hash e os campos sensíveis são cifrados em Java.
-- ============================================================

-- Limpeza (re-executável) na ordem das dependências
DELETE FROM COMENTARIO;
DELETE FROM CURTIDA;
DELETE FROM POST_MISSAO;
DELETE FROM POST_NOTICIA;
DELETE FROM POST_PLANO;
DELETE FROM POST;
DELETE FROM RESERVA;
DELETE FROM VIAGEM;
DELETE FROM COMPANHIA;
DELETE FROM CORPO_CELESTE;
DELETE FROM CATEGORIA;

-- ---------- CATEGORIA ----------
INSERT INTO CATEGORIA (id_categoria, nome, descricao, exige_profissional) VALUES
  (1, 'Suborbital',      'Voos curtos que tocam a borda do espaço e retornam.', 'N');
INSERT INTO CATEGORIA (id_categoria, nome, descricao, exige_profissional) VALUES
  (2, 'Orbital',         'Permanência em órbita baixa da Terra.',                'N');
INSERT INTO CATEGORIA (id_categoria, nome, descricao, exige_profissional) VALUES
  (3, 'Lunar',           'Viagens com destino à Lua.',                          'N');
INSERT INTO CATEGORIA (id_categoria, nome, descricao, exige_profissional) VALUES
  (4, 'Interplanetária', 'Travessias de longa duração (ex.: Marte).',           'S');

-- ---------- CORPO_CELESTE (dados reais aproximados) ----------
INSERT INTO CORPO_CELESTE (id_corpo, nome, tipo, gravidade, distancia_km, temp_media_c, duracao_dia_h, descricao) VALUES
  (1, 'Lua', 'SATELITE', 1.62, 384400, -20, 708.7,
   'Único satélite natural da Terra. Regolito fino e dias longos.');
INSERT INTO CORPO_CELESTE (id_corpo, nome, tipo, gravidade, distancia_km, temp_media_c, duracao_dia_h, descricao) VALUES
  (2, 'Marte', 'PLANETA', 3.72, 225000000, -63, 24.62,
   'Planeta vermelho. Dia (sol) muito parecido com o da Terra.');
INSERT INTO CORPO_CELESTE (id_corpo, nome, tipo, gravidade, distancia_km, temp_media_c, duracao_dia_h, descricao) VALUES
  (3, 'Estação Órbita Baixa', 'ESTACAO', 0, 420, 21, 1.5,
   'Estação em órbita baixa (~420 km). Microgravidade; volta a Terra a cada ~90 min.');

-- ---------- COMPANHIA ----------
INSERT INTO COMPANHIA (id_companhia, nome, frota, ano_fundacao, verificada) VALUES
  (1, 'Lunar Gateway Lines', 'Naves Selene I-III', 2031, 'S');
INSERT INTO COMPANHIA (id_companhia, nome, frota, ano_fundacao, verificada) VALUES
  (2, 'RedHorizon Aerospace', 'Cargueiros Ares MK-II', 2034, 'S');
INSERT INTO COMPANHIA (id_companhia, nome, frota, ano_fundacao, verificada) VALUES
  (3, 'Órbita Baixa Tours', 'Shuttle LEO', 2029, 'N');

-- ---------- VIAGEM (independente do feed) ----------
INSERT INTO VIAGEM (id_viagem, id_corpo, id_companhia, id_categoria, tipo, data_partida, duracao_dias, preco, vagas_total, vagas_disponiveis, status, imagem_url) VALUES
  (1, 1, 1, 3, 'LAZER',    DATE '2026-09-15',   7,  1200000.00, 12,  8, 'ABERTA',    'storage/viagens/lua-base.jpg');
INSERT INTO VIAGEM (id_viagem, id_corpo, id_companhia, id_categoria, tipo, data_partida, duracao_dias, preco, vagas_total, vagas_disponiveis, status, imagem_url) VALUES
  (2, 2, 2, 4, 'TRABALHO', DATE '2027-01-10', 540,  8500000.00,  6,  2, 'ABERTA',    'storage/viagens/marte-colonia.jpg');
INSERT INTO VIAGEM (id_viagem, id_corpo, id_companhia, id_categoria, tipo, data_partida, duracao_dias, preco, vagas_total, vagas_disponiveis, status, imagem_url) VALUES
  (3, 3, 3, 2, 'LAZER',    DATE '2026-07-20',   3,   450000.00, 20, 15, 'ABERTA',    'storage/viagens/estacao-leo.jpg');
INSERT INTO VIAGEM (id_viagem, id_corpo, id_companhia, id_categoria, tipo, data_partida, duracao_dias, preco, vagas_total, vagas_disponiveis, status, imagem_url) VALUES
  (4, 3, 3, 1, 'LAZER',    DATE '2026-06-30',   1,    95000.00, 30,  0, 'ENCERRADA', 'storage/viagens/suborbital.jpg');
INSERT INTO VIAGEM (id_viagem, id_corpo, id_companhia, id_categoria, tipo, data_partida, duracao_dias, preco, vagas_total, vagas_disponiveis, status, imagem_url) VALUES
  (5, 3, 3, 2, 'TRABALHO', DATE '2026-08-05',   5,   620000.00, 10,  6, 'ABERTA',    'storage/viagens/estacao-manutencao.jpg');

-- ---------- POST (feed do sistema: notícias e missões) ----------
-- Notícias (id_autor nulo = sistema)
INSERT INTO POST (id_post, tipo, titulo, texto, id_autor, id_corpo, imagem_url) VALUES
  (1, 'NOTICIA', 'Chuva de meteoros Perseidas atinge o pico em agosto',
   'O pico das Perseidas promete até 100 meteoros por hora no hemisfério norte.',
   NULL, NULL, 'storage/posts/perseidas.jpg');
INSERT INTO POST_NOTICIA (id_post, fonte, url, categoria_noticia) VALUES
  (1, 'Observatório Nacional', 'https://exemplo.org/perseidas', 'astronômico');

INSERT INTO POST (id_post, tipo, titulo, texto, id_autor, id_corpo, imagem_url) VALUES
  (2, 'NOTICIA', 'Turismo orbital bate recorde em 2026',
   'Número de voos orbitais comerciais cresceu 40% em relação ao ano anterior.',
   NULL, 3, 'storage/posts/turismo-orbital.jpg');
INSERT INTO POST_NOTICIA (id_post, fonte, url, categoria_noticia) VALUES
  (2, 'Space Connect Daily', 'https://exemplo.org/turismo-2026', 'mercado');

-- Missões verificadas (apontam para viagens existentes)
INSERT INTO POST (id_post, tipo, titulo, texto, id_autor, id_corpo, imagem_url) VALUES
  (3, 'MISSAO', 'Equipe de manutenção para a Estação Órbita Baixa',
   'Vaga para técnicos certificados em sistemas de suporte à vida.',
   NULL, 3, 'storage/posts/missao-estacao.jpg');
INSERT INTO POST_MISSAO (id_post, id_companhia, id_viagem, vagas, verificada) VALUES
  (3, 3, 5, 4, 'S');

INSERT INTO POST (id_post, tipo, titulo, texto, id_autor, id_corpo, imagem_url) VALUES
  (4, 'MISSAO', 'Tripulação científica para a colônia de Marte',
   'Seleção de pesquisadores para missão interplanetária de longa duração.',
   NULL, 2, 'storage/posts/missao-marte.jpg');
INSERT INTO POST_MISSAO (id_post, id_companhia, id_viagem, vagas, verificada) VALUES
  (4, 2, 2, 6, 'S');

-- ---------- Reposiciona o contador das IDENTITY p/ não colidir com a app ----------
BEGIN
  FOR t IN (
    SELECT table_name, column_name FROM user_tab_identity_cols
    WHERE table_name IN ('CATEGORIA','CORPO_CELESTE','COMPANHIA','VIAGEM','POST')
  ) LOOP
    EXECUTE IMMEDIATE 'ALTER TABLE ' || t.table_name || ' MODIFY ' || t.column_name ||
                      ' GENERATED BY DEFAULT ON NULL AS IDENTITY (START WITH LIMIT VALUE)';
  END LOOP;
END;
/

COMMIT;
