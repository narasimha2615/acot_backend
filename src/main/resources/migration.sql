-- PART 1: Enable the pgvector extension and convert the column
CREATE EXTENSION IF NOT EXISTS vector;

-- Alter the column from text to vector(3072) using casting.
-- pgvector allows text-to-vector casting if format is correct (e.g. '[0.1, 0.2, 0.3]').
ALTER TABLE transaction_embeddings 
  ALTER COLUMN embedding TYPE vector(3072) 
  USING (
    CASE 
      WHEN embedding IS NOT NULL AND embedding <> '' THEN embedding::vector(3072)
      ELSE NULL
    END
  );

-- PART 5: Create indexes
-- Note: PostgreSQL's default vector indexing (HNSW/IVFFlat) has a limit of 2,000 dimensions.
-- Since Gemini embeddings have 3,072 dimensions, these index creations are commented out by default.
--
-- If you are using pgvector 0.7.0+ or higher, you can use half-precision vectors (halfvec) 
-- to support up to 4,000 dimensions:
--
-- CREATE INDEX IF NOT EXISTS idx_transaction_embeddings_hnsw 
-- ON transaction_embeddings USING hnsw ((embedding::halfvec(3072)) halfvec_cosine_ops) 
-- WITH (m = 16, ef_construction = 64);
--
-- Otherwise, you should:
-- 1. Perform dimensionality reduction (e.g. PCA) to store <= 2000 dimensions.
-- 2. Run sequential scans (no index) which avoids the limit completely and is very fast for small-to-medium tables.
--
-- -- 1. IVFFlat Index (Inverted File Flat)
-- CREATE INDEX IF NOT EXISTS idx_transaction_embeddings_ivfflat 
-- ON transaction_embeddings USING ivfflat (embedding vector_cosine_ops) 
-- WITH (lists = 100);

-- -- 2. HNSW Index (Hierarchical Navigable Small World)
-- CREATE INDEX IF NOT EXISTS idx_transaction_embeddings_hnsw 
-- ON transaction_embeddings USING hnsw (embedding vector_cosine_ops) 
-- WITH (m = 16, ef_construction = 64);

/*
PRODUCTION RECOMMENDATION: HNSW Index
--------------------------------------
For a production dataset with millions of records (DLD, Ejari, Oqood) coupled with an active
real-time scheduler flow, HNSW is highly recommended over IVFFlat for the following reasons:

1. Incremental Updates: HNSW allows indexes to be built and modified on the fly. When our scheduler
   inserts new transactions, the index remains highly performant. IVFFlat, on the other hand,
   requires a predefined list of centroids. If new data changes the distribution of centroids,
   search accuracy (recall) degrades rapidly unless you run complete periodic rebuilds (REINDEX).

2. Search Performance & Recall: HNSW maps a Hierarchical Navigable Small World graph, providing 
   superior recall at high queries-per-second (QPS) with very low latencies compared to IVFFlat.

3. Build Flow: HNSW does not require a "training" step. IVFFlat requires a populated table
   (minimum recommended 1,000 to 10,000 records) to compute clusters during index creation; building
   it on an empty table is highly discouraged. HNSW can be safely created on an empty database.

Note on HNSW Cost: HNSW index creation is slower and consumes more memory (roughly 1.5 - 2GB of RAM
per million 3072-dimension vectors). Ensure system memory is sized accordingly so the graph structures
reside in RAM.
*/
