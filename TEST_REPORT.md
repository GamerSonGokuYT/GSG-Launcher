# Test raporu (bu sandbox'ta gerçekten çalıştırılanlar)
- GSG çekirdek testleri (5 JUnit): GEÇTİ — 26 tema, JSON gidiş-dönüş, hatalı girdi, çözücü histerezisi, güç tasarrufu, blur sınırı.
- CardGrid GridEngineTest (46) + GridEnginePerfTest (5): 51/51 GEÇTİ (kotlinc + JUnitCore, Compose taslaklarıyla). validate ≈44.5 ms/çağrı (hedef <50 ms, sınıra yakın; makineye bağlı), reflow ≈14.9 ms.
- CardGridStateTest (23): ÇALIŞTIRILAMADI (gerçek Compose gerekir). Test/eşik değiştirilmedi.
- XML dize dosyaları: ayrıştırma geçti.
- Gradle derleme, APK, Rust/NDK, cihaz testi: YAPILMADI (SDK/NDK/ağ yok). Derlemeyi sizin makinenizde build.sh yapacak; hata çıkarsa çıktıyı gönderin.
