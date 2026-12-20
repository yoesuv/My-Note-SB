-- Indexes on foreign key columns used by user-scoped queries and bulk category clears.
-- PostgreSQL does not automatically create indexes for FK columns.

CREATE INDEX IF NOT EXISTS idx_categories_user_id
    ON dbo.categories (user_id);

CREATE INDEX IF NOT EXISTS idx_notes_user_id
    ON dbo.notes (user_id);

CREATE INDEX IF NOT EXISTS idx_notes_user_category
    ON dbo.notes (user_id, category_id);

CREATE INDEX IF NOT EXISTS idx_notes_category_id
    ON dbo.notes (category_id);
