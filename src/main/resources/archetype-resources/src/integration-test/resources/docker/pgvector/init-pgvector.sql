-- Provision the pgvector extension and the embeddings table for the LANGCHAIN4JEMBEDDING
-- backend's PGVECTOR vendor. The schema matches exactly what langchain4j-pgvector's
-- PgVectorEmbeddingStore would create with createTable(true) (dimension 384 = AllMiniLmL6V2,
-- combined-JSON metadata storage). The app uses createTable(false) so the store bean does not
-- open a DB connection at construction time (which would break unit tests).
CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE IF NOT EXISTS embeddings (
    embedding_id UUID PRIMARY KEY,
    embedding vector(384),
    text TEXT NULL,
    metadata JSON NULL
);
