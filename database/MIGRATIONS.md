# Room database migrations

The Room schema is versioned and exported to `schemas/`. Keep these JSON schema snapshots in
version control; they are the baseline for migration generation and migration tests.

When changing an entity or database schema:

1. Increment `HabitsRoomDatabase`'s version.
2. Add an `@AutoMigration` for schema-only changes Room can safely infer, or implement a
   `Migration(from, to)` for data transformations and register it in `HabitsDatabaseMigrations.all`.
3. Run the database compiler/build so the new schema snapshot is generated, then commit it.
4. Add a migration test that opens a database created from the previous schema, migrates it,
   and verifies both the resulting schema and retained user data.

Do not use `fallbackToDestructiveMigration()` or its downgrade variant in production: these
can silently erase users' habits.
