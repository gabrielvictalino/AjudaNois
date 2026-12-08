-- Roda antes do Hibernate. As colunas abaixo saíram do sistema, mas continuam obrigatórias nos bancos
-- criados antes da mudança: com um valor padrão, as postagens novas são gravadas neles também.
ALTER TABLE IF EXISTS PST_POSTAGEM ALTER COLUMN IF EXISTS PST_URGENTE SET DEFAULT FALSE;
ALTER TABLE IF EXISTS PST_POSTAGEM ALTER COLUMN IF EXISTS PST_COMUNICADO SET DEFAULT FALSE;
