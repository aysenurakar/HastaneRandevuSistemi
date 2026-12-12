# Hastane Randevu Yönetim Sistemi

## Proje Amacı
Kırklareli Üniversitesi Mühendislik Fakültesi Yazılım Mühendisliği Bölümü "Yazılım Mimarisi ve Tasarımı" dersi kapsamında geliştirilen bu projenin amacı; hastaların branş ve doktor seçerek randevu alabilmesini, doktorların çalışma saatlerini yönetip randevu durumlarını ve muayene notlarını güncelleyebilmesini, personelin ise kullanıcı/doktor/hasta kayıtları ve randevu süreçlerini rol bazlı yetkilerle yönetebilmesini sağlayan masaüstü bir Hastane Randevu Yönetim Sistemi sunmaktır.

## Özellikler
- **Rol Bazlı Kimlik Doğrulama ve Yetkilendirme:** Hasta, Doktor ve Personel rolleri için ayrı ekranlar ve yetki kontrolleri.
- **Hasta İşlemleri:**
  - Profil bilgilerini görüntüleme ve güncelleme (ad, soyad, telefon, e-posta, yaş, kilo, kan grubu).
  - Doktor adına veya branşa göre arama yapma ve uygun saat dilimlerini görüntüleme.
  - Randevu oluşturma, randevu saatini güncelleme, randevuyu iptal etme ve randevularını listeleme.
- **Doktor İşlemleri:**
  - Çalışma gün ve saatlerini ekleme, listeleme ve kendi çalışma saatini silme.
  - Kendi randevularını görüntüleme, randevu durumunu güncelleme (`Planlandı`, `Tamamlandı`, `Gelmedi`, `İptal`) ve muayene notu ekleme.
- **Personel İşlemleri:**
  - Yeni hasta ve doktor kaydı oluşturma, listeleme ve hasta kaydı silme.
  - Yeni branş ekleme ve çalışma saati tanımlama.
  - Tüm randevuları listeleme, yoğunluk durumunu görüntüleme ve randevu kaydı silme.
- **İş Kuralları ve Durum Yönetimi:** Çakışan randevuların engellenmesi, 20 dakikalık randevu dilimleri, geçersiz durum geçişlerinin engellenmesi ve bildirim sistemi üzerinden olayların iletilmesi.

## Kullanılan Teknolojiler
- **Programlama Dili:** Java (Java Swing arayüzü)
- **Veritabanı:** MySQL ve JDBC (`mysql-connector-j`)
- **Mimari ve Yapı:** Katmanlı mimari (`ui`, `service`, `dao`, `model`, `pattern`)
- **Soyut Sınıflar (Abstract Class):** `Kullanici` (alt sınıfları: `Hasta`, `Doktor`, `Personel`) ve `Bildirim` (alt sınıfı: `SistemBildirimi`)
- **Tasarım Desenleri:** Singleton, Factory, Observer, State, Strategy, Facade.
## Tasarım Desenleri ve Uygulama Noktaları
| Tasarım Deseni | Türü | İlgili Sınıf / Arayüz | Kullanım Amacı |
| :--- | :--- | :--- | :--- |
| **Singleton** | Yaratımsal | `DatabaseConnection` | Veritabanı bağlantısının tek bir örnek üzerinden yönetilmesi ve bağlantı sızıntısının önlenmesi. |
| **Factory** | Yaratımsal | `KullaniciFactory` | Kullanıcı rolüne (`Hasta`, `Doktor`, `Personel`) göre uygun alt sınıf nesnesinin üretilmesi. |
| **Observer** | Davranışsal | `RandevuYoneticisi`, `RandevuObserver` | Randevu oluşturma, güncelleme ve iptal işlemlerinde ilgili arayüz panellerinin otomatik güncellenmesi. |
| **State** | Davranışsal | `RandevuDurumu` ve alt durum sınıfları | Randevunun `Planlandı`, `Tamamlandı`, `Gelmedi`, `İptal` durumları arasındaki geçiş kurallarının yönetimi. |
| **Strategy** | Davranışsal | `AramaStratejisi` (`IsmeGoreArama`, `BransaGoreArama`) | Doktor arama algoritmasının isme veya branşa göre çalışma zamanında dinamik değiştirilmesi. |
| **Facade** | Yapısal | `RandevuFacade` | Çakışma kontrolü, veritabanı kaydı ve bildirim gönderme adımlarının tek bir metot arkasında toplanması. |

## Proje Klasör Yapısı
```text
HastaneRandevuSistemi/
├── src/
│   ├── Main.java              # Uygulama başlangıç noktası (GirisEkrani başlatıcı)
│   ├── ui/                    # Java Swing kullanıcı arayüzü ekranları
│   ├── service/               # İş kuralları ve yönetim servisleri
│   ├── dao/                   # Veritabanı erişim (CRUD) ve bağlantı sınıfları
│   ├── model/                 # Entity ve Abstract sınıflar (Kullanici, Bildirim vb.)
│   └── pattern/               # Tasarım desenleri (Factory, State, Strategy, Observer, Facade)
├── database.sql               # MySQL tablo yapıları ve başlangıç test verileri
└── README.md                  # Proje dokümantasyonu
```

## Kurulum ve Çalıştırma Adımları
1. **Depoyu Klonlayın:**
   `git clone https://github.com/aysenurakar/HastaneRandevuSistemi.git`
2. **MySQL Veritabanını Hazırlayın:**
   - MySQL sunucusunu başlatın.
   - `hastane_randevu_db` veritabanını oluşturun (`jdbc:mysql://localhost:3306/hastane_randevu_db?useSSL=false&serverTimezone=UTC`).
   - `database.sql` betiğini içe aktarın ve `KULLANICILAR`, `BRANSLAR`, `DOKTORLAR`, `CALISMA_SAATLERI`, `RANDEVULAR` tablolarının oluştuğunu doğrulayın.
   - `src/dao/DatabaseConnection.java` dosyasındaki kullanıcı adı ve şifre bilgilerini kendi yerel MySQL ortamınıza göre düzenleyin.
3. **JDBC Sürücüsünü Ekleyin:**
   - `mysql-connector-j` JAR dosyasını proje kütüphanelerine (`classpath / libraries`) ekleyin.
4. **Uygulamayı Çalıştırın:**
   - Projeyi IDE'de (örneğin IntelliJ IDEA) açın ve `src/Main.java` sınıfını çalıştırarak giriş ekranını açın.
5. **Test Kullanıcı Bilgileri:**
   - **Hasta:** `hasta@test.com` / `1234`
   - **Doktor:** `doktor1@test.com` / `1234`
   - **Personel:** `personel@test.com` / `1234`

## Ekip Üyeleri ve GitHub Profil Bağlantıları
- **Ayşenur Akar** — GitHub: https://github.com/aysenurakar
- **Ayşe Toptaş** — GitHub: https://github.com/Aysetoptas
- **Ecem Sevinç** — GitHub: https://github.com/ecemsevinc