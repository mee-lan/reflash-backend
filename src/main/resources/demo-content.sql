INSERT INTO courses (id, name, description, grade, academic_year) VALUES
(1, 'Computer Networks', 'Learn network fundamentals one recall at a time.', '12', '2026'),
(2, 'Database Systems', 'Practice keys, transactions and indexing.', '12', '2026');
INSERT INTO decks (id, name, description, course_id, crt) VALUES
(1, 'Networking essentials', 'Start here: six short cards for your first study session.', 1, DATEDIFF(SECOND, TIMESTAMP '1970-01-01 00:00:00', CURRENT_DATE)),
(2, 'Relational thinking', 'A compact introduction to reliable data.', 2, DATEDIFF(SECOND, TIMESTAMP '1970-01-01 00:00:00', CURRENT_DATE));
INSERT INTO notes (id, front, back, additional_context, deck_id, crt) VALUES
(1, 'What does DNS do?', 'Translates domain names into IP addresses.', 'A browser usually consults a recursive resolver.', 1, DATEDIFF(SECOND, TIMESTAMP '1970-01-01 00:00:00', NOW())),
(2, 'How do TCP and UDP differ?', 'TCP provides a reliable ordered byte stream. UDP sends datagrams without those guarantees.', 'Applications choose based on their needs.', 1, DATEDIFF(SECOND, TIMESTAMP '1970-01-01 00:00:00', NOW())),
(3, 'What does HTTPS protect?', 'HTTP traffic in transit using TLS.', 'Certificate validation authenticates the server.', 1, DATEDIFF(SECOND, TIMESTAMP '1970-01-01 00:00:00', NOW())),
(4, 'What is a subnet?', 'A logical division of an IP network.', 'A CIDR prefix identifies its network portion.', 1, DATEDIFF(SECOND, TIMESTAMP '1970-01-01 00:00:00', NOW())),
(5, 'What does a reverse proxy do?', 'Receives client requests and forwards them to an application server.', 'It can also terminate TLS.', 1, DATEDIFF(SECOND, TIMESTAMP '1970-01-01 00:00:00', NOW())),
(6, 'What is HTTP status 429?', 'Too Many Requests.', 'Clients should respect rate limits and retry guidance.', 1, DATEDIFF(SECOND, TIMESTAMP '1970-01-01 00:00:00', NOW())),
(7, 'What is a primary key?', 'A column or set of columns that uniquely identifies a row.', 'Primary keys must be unique and non-null.', 2, DATEDIFF(SECOND, TIMESTAMP '1970-01-01 00:00:00', NOW())),
(8, 'What does a foreign key enforce?', 'A relationship between rows in different tables.', 'It helps maintain referential integrity.', 2, DATEDIFF(SECOND, TIMESTAMP '1970-01-01 00:00:00', NOW())),
(9, 'What is an index?', 'A data structure that speeds up selected queries.', 'Indexes trade storage and write overhead for faster reads.', 2, DATEDIFF(SECOND, TIMESTAMP '1970-01-01 00:00:00', NOW())),
(10, 'What does transaction atomicity mean?', 'All operations in a transaction succeed together or are rolled back.', 'Atomicity is one of the ACID properties.', 2, DATEDIFF(SECOND, TIMESTAMP '1970-01-01 00:00:00', NOW()));

ALTER TABLE courses ALTER COLUMN id RESTART WITH 100;
ALTER TABLE decks ALTER COLUMN id RESTART WITH 100;
ALTER TABLE notes ALTER COLUMN id RESTART WITH 100;
