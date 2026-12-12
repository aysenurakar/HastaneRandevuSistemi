CREATE DATABASE IF NOT EXISTS hastane_randevu_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE hastane_randevu_db;

CREATE TABLE IF NOT EXISTS KULLANICILAR (
    kullanici_id INT AUTO_INCREMENT PRIMARY KEY,
    ad VARCHAR(50) NOT NULL,
    soyad VARCHAR(50) NOT NULL,
    tc_no VARCHAR(11) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    telefon VARCHAR(15) NOT NULL,
    sifre VARCHAR(255) NOT NULL,
    rol VARCHAR(20) NOT NULL,
    yas INT NULL,
    kilo DOUBLE NULL,
    kan_grubu VARCHAR(10) NULL
);

CREATE TABLE IF NOT EXISTS BRANSLAR (
    brans_id INT AUTO_INCREMENT PRIMARY KEY,
    brans_adi VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS DOKTORLAR (
    doktor_id INT AUTO_INCREMENT PRIMARY KEY,
    kullanici_id INT NOT NULL UNIQUE,
    brans_id INT NOT NULL,
    poliklinik VARCHAR(100) NOT NULL,
    CONSTRAINT fk_doktor_kullanici FOREIGN KEY (kullanici_id) REFERENCES KULLANICILAR(kullanici_id),
    CONSTRAINT fk_doktor_brans FOREIGN KEY (brans_id) REFERENCES BRANSLAR(brans_id)
);

CREATE TABLE IF NOT EXISTS CALISMA_SAATLERI (
    saat_id INT AUTO_INCREMENT PRIMARY KEY,
    doktor_id INT NOT NULL,
    gun VARCHAR(20) NOT NULL,
    baslangic_saati TIME NOT NULL,
    bitis_saati TIME NOT NULL,
    CONSTRAINT fk_calisma_doktor FOREIGN KEY (doktor_id) REFERENCES DOKTORLAR(doktor_id)
);

CREATE TABLE IF NOT EXISTS RANDEVULAR (
    randevu_id INT AUTO_INCREMENT PRIMARY KEY,
    hasta_id INT NOT NULL,
    doktor_id INT NOT NULL,
    tarih DATE NOT NULL,
    saat TIME NOT NULL,
    durum VARCHAR(20) NOT NULL DEFAULT 'Planlandı',
    muayene_notu TEXT NULL,
    CONSTRAINT fk_randevu_hasta FOREIGN KEY (hasta_id) REFERENCES KULLANICILAR(kullanici_id),
    CONSTRAINT fk_randevu_doktor FOREIGN KEY (doktor_id) REFERENCES DOKTORLAR(doktor_id)
);

INSERT IGNORE INTO BRANSLAR (brans_adi) VALUES
('Kardiyoloji'),
('Dahiliye'),
('Göz Hastalıkları'),
('Ortopedi ve Travmatoloji'),
('Nöroloji'),
('Kulak Burun Boğaz (KBB)'),
('Dermatoloji'),
('Çocuk Sağlığı ve Hastalıkları'),
('Genel Cerrahi'),
('Psikiyatri'),
('Kadın Hastalıkları ve Doğum'),
('Üroloji'),
('Fiziksel Tıp ve Rehabilitasyon');

INSERT IGNORE INTO KULLANICILAR (ad, soyad, tc_no, email, telefon, sifre, rol) VALUES
('Ayşe', 'Yılmaz', '11111111111', 'hasta@test.com', '05551112233', '1234', 'HASTA'),
('Mehmet', 'Kaya', '22222222222', 'doktor1@test.com', '05552223344', '1234', 'DOKTOR'),
('Zeynep', 'Demir', '33333333333', 'doktor2@test.com', '05553334455', '1234', 'DOKTOR'),
('Ali', 'Çelik', '44444444444', 'personel@test.com', '05554445566', '1234', 'PERSONEL'),
('Kemal', 'Aydın', '22222222203', 'doktor3@test.com', '05552220003', '1234', 'DOKTOR'),
('Selin', 'Korkmaz', '22222222204', 'doktor4@test.com', '05552220004', '1234', 'DOKTOR'),
('Burak', 'Şahin', '22222222205', 'doktor5@test.com', '05552220005', '1234', 'DOKTOR'),
('Elif', 'Yıldız', '22222222206', 'doktor6@test.com', '05552220006', '1234', 'DOKTOR'),
('Hakan', 'Öztürk', '22222222207', 'doktor7@test.com', '05552220007', '1234', 'DOKTOR'),
('Deniz', 'Arslan', '22222222208', 'doktor8@test.com', '05552220008', '1234', 'DOKTOR'),
('Mert', 'Doğan', '22222222209', 'doktor9@test.com', '05552220009', '1234', 'DOKTOR'),
('Ceren', 'Polat', '22222222210', 'doktor10@test.com', '05552220010', '1234', 'DOKTOR'),
('Onur', 'Kılıç', '22222222211', 'doktor11@test.com', '05552220011', '1234', 'DOKTOR'),
('İrem', 'Aslan', '22222222212', 'doktor12@test.com', '05552220012', '1234', 'DOKTOR'),
('Kaan', 'Çetin', '22222222213', 'doktor13@test.com', '05552220013', '1234', 'DOKTOR'),
('Büşra', 'Kara', '22222222214', 'doktor14@test.com', '05552220014', '1234', 'DOKTOR'),
('Emre', 'Koç', '22222222215', 'doktor15@test.com', '05552220015', '1234', 'DOKTOR'),
('Pınar', 'Kurt', '22222222216', 'doktor16@test.com', '05552220016', '1234', 'DOKTOR'),
('Tarık', 'Özdemir', '22222222217', 'doktor17@test.com', '05552220017', '1234', 'DOKTOR'),
('Gizem', 'Yavuz', '22222222218', 'doktor18@test.com', '05552220018', '1234', 'DOKTOR'),
('Volkan', 'Aksoy', '22222222219', 'doktor19@test.com', '05552220019', '1234', 'DOKTOR'),
('Melis', 'Turan', '22222222220', 'doktor20@test.com', '05552220020', '1234', 'DOKTOR'),
('Serkan', 'Güneş', '22222222221', 'doktor21@test.com', '05552220021', '1234', 'DOKTOR'),
('Derya', 'Sarı', '22222222299', 'doktor22@test.com', '05552220022', '1234', 'DOKTOR'),
('Eren', 'Taş', '22222222223', 'doktor23@test.com', '05552220023', '1234', 'DOKTOR'),
('Nazlı', 'Bozkurt', '22222222224', 'doktor24@test.com', '05552220024', '1234', 'DOKTOR'),
('Cem', 'Avcı', '22222222225', 'doktor25@test.com', '05552220025', '1234', 'DOKTOR'),
('Seda', 'Yalçın', '22222222226', 'doktor26@test.com', '05552220026', '1234', 'DOKTOR'),
('Furkan', 'Bulut', '22222222227', 'doktor27@test.com', '05552220027', '1234', 'DOKTOR'),
('Esra', 'Erdoğan', '22222222228', 'doktor28@test.com', '05552220028', '1234', 'DOKTOR'),
('Yiğit', 'Karahan', '22222222229', 'doktor29@test.com', '05552220029', '1234', 'DOKTOR'),
('Tuğçe', 'Acar', '22222222230', 'doktor30@test.com', '05552220030', '1234', 'DOKTOR'),
('Barış', 'Kaplan', '22222222231', 'doktor31@test.com', '05552220031', '1234', 'DOKTOR'),
('Hande', 'Uçar', '22222222232', 'doktor32@test.com', '05552220032', '1234', 'DOKTOR'),
('Oğuz', 'Tekin', '22222222233', 'doktor33@test.com', '05552220033', '1234', 'DOKTOR'),
('Berna', 'Şimşek', '22222222234', 'doktor34@test.com', '05552220034', '1234', 'DOKTOR'),
('Kadir', 'Yücel', '22222222235', 'doktor35@test.com', '05552220035', '1234', 'DOKTOR'),
('Merve', 'Özer', '22222222236', 'doktor36@test.com', '05552220036', '1234', 'DOKTOR');

INSERT INTO DOKTORLAR (kullanici_id, brans_id, poliklinik)
SELECT k.kullanici_id, b.brans_id, v.poliklinik
FROM (
    SELECT 'doktor1@test.com' AS email, 'Kardiyoloji' AS brans, 'Kardiyoloji Polikliniği 1' AS poliklinik UNION ALL
    SELECT 'doktor2@test.com', 'Dahiliye', 'Dahiliye Polikliniği 2' UNION ALL
    SELECT 'doktor3@test.com', 'Kardiyoloji', 'Kardiyoloji Polikliniği 2' UNION ALL
    SELECT 'doktor4@test.com', 'Kardiyoloji', 'Kardiyoloji Polikliniği 3' UNION ALL
    SELECT 'doktor5@test.com', 'Dahiliye', 'Dahiliye Polikliniği 1' UNION ALL
    SELECT 'doktor6@test.com', 'Dahiliye', 'Dahiliye Polikliniği 3' UNION ALL
    SELECT 'doktor7@test.com', 'Göz Hastalıkları', 'Göz Hastalıkları Polikliniği 1' UNION ALL
    SELECT 'doktor8@test.com', 'Göz Hastalıkları', 'Göz Hastalıkları Polikliniği 2' UNION ALL
    SELECT 'doktor9@test.com', 'Göz Hastalıkları', 'Göz Hastalıkları Polikliniği 3' UNION ALL
    SELECT 'doktor10@test.com', 'Ortopedi ve Travmatoloji', 'Ortopedi Polikliniği 1' UNION ALL
    SELECT 'doktor11@test.com', 'Ortopedi ve Travmatoloji', 'Ortopedi Polikliniği 2' UNION ALL
    SELECT 'doktor12@test.com', 'Ortopedi ve Travmatoloji', 'Ortopedi Polikliniği 3' UNION ALL
    SELECT 'doktor13@test.com', 'Nöroloji', 'Nöroloji Polikliniği 1' UNION ALL
    SELECT 'doktor14@test.com', 'Nöroloji', 'Nöroloji Polikliniği 2' UNION ALL
    SELECT 'doktor15@test.com', 'Nöroloji', 'Nöroloji Polikliniği 3' UNION ALL
    SELECT 'doktor16@test.com', 'Kulak Burun Boğaz (KBB)', 'KBB Polikliniği 1' UNION ALL
    SELECT 'doktor17@test.com', 'Kulak Burun Boğaz (KBB)', 'KBB Polikliniği 2' UNION ALL
    SELECT 'doktor18@test.com', 'Dermatoloji', 'Dermatoloji Polikliniği 1' UNION ALL
    SELECT 'doktor19@test.com', 'Dermatoloji', 'Dermatoloji Polikliniği 2' UNION ALL
    SELECT 'doktor20@test.com', 'Çocuk Sağlığı ve Hastalıkları', 'Çocuk Sağlığı Polikliniği 1' UNION ALL
    SELECT 'doktor21@test.com', 'Çocuk Sağlığı ve Hastalıkları', 'Çocuk Sağlığı Polikliniği 2' UNION ALL
    SELECT 'doktor22@test.com', 'Çocuk Sağlığı ve Hastalıkları', 'Çocuk Sağlığı Polikliniği 3' UNION ALL
    SELECT 'doktor23@test.com', 'Çocuk Sağlığı ve Hastalıkları', 'Çocuk Sağlığı Polikliniği 4' UNION ALL
    SELECT 'doktor24@test.com', 'Genel Cerrahi', 'Genel Cerrahi Polikliniği 1' UNION ALL
    SELECT 'doktor25@test.com', 'Genel Cerrahi', 'Genel Cerrahi Polikliniği 2' UNION ALL
    SELECT 'doktor26@test.com', 'Genel Cerrahi', 'Genel Cerrahi Polikliniği 3' UNION ALL
    SELECT 'doktor27@test.com', 'Psikiyatri', 'Psikiyatri Polikliniği 1' UNION ALL
    SELECT 'doktor28@test.com', 'Psikiyatri', 'Psikiyatri Polikliniği 2' UNION ALL
    SELECT 'doktor29@test.com', 'Kadın Hastalıkları ve Doğum', 'Kadın Doğum Polikliniği 1' UNION ALL
    SELECT 'doktor30@test.com', 'Kadın Hastalıkları ve Doğum', 'Kadın Doğum Polikliniği 2' UNION ALL
    SELECT 'doktor31@test.com', 'Kadın Hastalıkları ve Doğum', 'Kadın Doğum Polikliniği 3' UNION ALL
    SELECT 'doktor32@test.com', 'Üroloji', 'Üroloji Polikliniği 1' UNION ALL
    SELECT 'doktor33@test.com', 'Üroloji', 'Üroloji Polikliniği 2' UNION ALL
    SELECT 'doktor34@test.com', 'Fiziksel Tıp ve Rehabilitasyon', 'FTR Polikliniği 1' UNION ALL
    SELECT 'doktor35@test.com', 'Fiziksel Tıp ve Rehabilitasyon', 'FTR Polikliniği 2' UNION ALL
    SELECT 'doktor36@test.com', 'Göz Hastalıkları', 'Göz Hastalıkları Polikliniği 4'
) v
JOIN KULLANICILAR k ON k.email = v.email
JOIN BRANSLAR b ON b.brans_adi = v.brans
WHERE NOT EXISTS (SELECT 1 FROM DOKTORLAR d WHERE d.kullanici_id = k.kullanici_id);

INSERT INTO CALISMA_SAATLERI (doktor_id, gun, baslangic_saati, bitis_saati)
SELECT d.doktor_id, g.gun_adi, '09:00:00', '11:00:00'
FROM DOKTORLAR d
JOIN KULLANICILAR k ON d.kullanici_id = k.kullanici_id
CROSS JOIN (
    SELECT 'Pazartesi' AS gun_adi UNION ALL
    SELECT 'Salı' UNION ALL
    SELECT 'Çarşamba' UNION ALL
    SELECT 'Perşembe' UNION ALL
    SELECT 'Cuma' UNION ALL
    SELECT 'Cumartesi' UNION ALL
    SELECT 'Pazar'
) g
WHERE k.email = 'doktor1@test.com'
AND NOT EXISTS (SELECT 1 FROM CALISMA_SAATLERI cs WHERE cs.doktor_id = d.doktor_id);

INSERT INTO CALISMA_SAATLERI (doktor_id, gun, baslangic_saati, bitis_saati)
SELECT d.doktor_id, g.gun_adi, '09:00:00', '12:00:00'
FROM DOKTORLAR d
CROSS JOIN (
    SELECT 'Pazartesi' AS gun_adi UNION ALL
    SELECT 'Salı' UNION ALL
    SELECT 'Çarşamba' UNION ALL
    SELECT 'Perşembe' UNION ALL
    SELECT 'Cuma' UNION ALL
    SELECT 'Cumartesi' UNION ALL
    SELECT 'Pazar'
) g
WHERE NOT EXISTS (
    SELECT 1 FROM CALISMA_SAATLERI cs WHERE cs.doktor_id = d.doktor_id
);

DELETE FROM CALISMA_SAATLERI
WHERE saat_id > 0 AND gun IN ('Cumartesi', 'Pazar');