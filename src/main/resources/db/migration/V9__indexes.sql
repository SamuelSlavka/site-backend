-- Postgres does not index foreign keys automatically; these back the hot lookups.

-- dashboard: measurements of one device ordered/filtered by time
CREATE INDEX IF NOT EXISTS idx_measurement_device_measured_at ON measurement (device_id, measured_at);

-- wiki: recursive section tree walk and per-article lookups
CREATE INDEX IF NOT EXISTS idx_section_super_section_id ON section (super_section_id);
CREATE INDEX IF NOT EXISTS idx_section_article_id ON section (article_id);
CREATE INDEX IF NOT EXISTS idx_categories_article_id ON categories (article_id);

-- weather import: delete/replace by forecast, cascade to descriptions
CREATE INDEX IF NOT EXISTS idx_weather_forecast_id ON weather (forecast_id);
CREATE INDEX IF NOT EXISTS idx_weather_description_weather_id ON weather_description (weather_id);
