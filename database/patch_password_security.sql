-- Run once on an existing db_klinik_gigi database before launching the updated application.
-- The application will migrate legacy plaintext passwords to salted PBKDF2 hashes
-- during the first login. Security-answer hashes are created when a user enrolls.

ALTER TABLE `pengguna`
  MODIFY COLUMN `password` varchar(255) DEFAULT NULL,
  ADD COLUMN `security_question` varchar(255) DEFAULT NULL,
  ADD COLUMN `security_answer_hash` varchar(255) DEFAULT NULL;
