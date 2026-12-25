INSERT INTO restaurant_tables (table_number, capacity, location, active) VALUES
                                                                             ('T1', 2, 'INSIDE', TRUE),
                                                                             ('T2', 4, 'INSIDE', TRUE),
                                                                             ('T3', 4, 'TERRACE', TRUE),
                                                                             ('T4', 2, 'WINDOW', TRUE),
                                                                             ('T5', 6, 'INSIDE', TRUE),
                                                                             ('B1', 2, 'BAR', TRUE),
                                                                             ('B2', 2, 'BAR', TRUE)
    ON CONFLICT (table_number) DO NOTHING;