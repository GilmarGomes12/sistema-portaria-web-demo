-- Adiciona campos de saída ao histórico de ex-moradores (soft-delete enriquecido)
ALTER TABLE moradores ADD COLUMN IF NOT EXISTS data_saida  TIMESTAMPTZ;
ALTER TABLE moradores ADD COLUMN IF NOT EXISTS motivo_saida VARCHAR(255);
