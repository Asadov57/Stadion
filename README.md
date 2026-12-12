# Məktəb Stadionu Rezervasiya və İdarəetmə Sistemi

Java 21, Spring Boot 3, PostgreSQL (və ehtiyat H2 profili), HTML5, CSS3 və saf Vanilla JavaScript ilə qurulmuş tam funksional (Full-Stack) stadion rezervasiya tətbiqi.

## Əsas Xüsusiyyətlər
- **Saatlıq rezervasiya (`09:00 – 17:00`):** 1 saatlıq 8 interval, hər saat üçün yalnız 1 unikal şagird.
- **Təkrar rezervasiyanın avtomatik rəddi:** Eyni şagird digər saat üçün ikinci dəfə müraciət edərsə, sistem avtomatik rədd edir.
- **Məktəb e-poçt yoxlaması:** Yalnız `@std.beu.edu.az` ünvanları qəbul olunur.
- **Müəllim / Admin təsdiqi:** Həm rezervasiya, həm də şagirdin səbəb yazaraq göndərdiyi ləğv müraciəti admin təsdiqindən keçir.
- **Şagird / E-poçt bloklama:** Admin istədiyi şagirdi bloklaya və bloku aça bilər.
- **Stadion statusu:** `Açıqdır`, `Təmirdədir`, `Bağlıdır` statuslarının canlı idarəedilməsi.
- **Dizayn:** Light/Dark tema dəstəyi, mobil uyğunluq və tam Azərbaycan dili.

## Quraşdırma və İşə Salma

1. `application-local.properties.example` faylını `application-local.properties` adı ilə kopyalayın və öz PostgreSQL + Admin məlumatlarınızı daxil edin (`application-local.properties` Git-dən kənarda saxlanılır).
2. PostgreSQL-də verilənlər bazasını yaradın (cədvəllər avtomatik yaranır).
3. Layihəni yığın və işə salın:
   ```powershell
   mvn clean package
   java -jar target\school-stadium-reservation-1.0.0.jar
   ```
   *(və ya Windows-da `start.bat` faylına iki dəfə klikləyin)*

4. Brauzerdə açın:
   - Əsas səhifə: `http://localhost:8080`
   - Admin girişi: `http://localhost:8080/#admin`

## İnternetdə Yayımlama (Render.com + Neon.tech)
1. [Neon.tech](https://neon.tech) saytında pulsuz PostgreSQL layihəsi yaradın və `Connection string` (`postgresql://...`) linkini kopyalayın.
2. [Render.com](https://render.com) saytında **New + → Web Service** seçib bu GitHub repozitoriyasını qoşun (`Runtime: Docker`, `Instance Type: Free`, `Health Check Path: /api/health`).
3. **Environment Variables** bölməsində 3 dəyişən əlavə edin:
   - `DATABASE_URL` = Neon.tech connection string
   - `ADMIN_USERNAME` = istədiyiniz admin adı
   - `ADMIN_PASSWORD` = istədiyiniz admin şifrəsi
4. **Deploy Web Service** basın — bir neçə dəqiqəyə `https://...onrender.com` ünvanınız aktiv olacaq.
