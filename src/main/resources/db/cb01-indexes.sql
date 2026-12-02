CREATE UNIQUE INDEX IF NOT EXISTS uq_vinculo_equipe_colaborador_ativo
    ON vinculo_equipe (colaborador_id) WHERE data_termino IS NULL;

CREATE INDEX IF NOT EXISTS ix_vinculo_equipe_membros_ativos
    ON vinculo_equipe (equipe_id) WHERE data_termino IS NULL;
