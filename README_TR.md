# GSG Launcher 26.0.1

ZalithLauncher 2 (2.9.3 tabanı, commit `455008b`) üzerine kurulu, GSG markalı Minecraft Java Edition Android launcher'ı.
Uygulama kimliği: `gsg.real.gsglauncher` · Sürüm: `26.0.1` (versionCode `260001`) · Hedef: Universal APK (tüm ABI)

> **ÖNEMLİ DÜRÜSTLÜK NOTU:** Bu kod, Android SDK ve Maven erişimi olmayan bir ortamda yazıldı. **Proje burada DERLENMEDİ ve bir cihazda ÇALIŞTIRILMADI.**
> Yalnızca saf-Kotlin çekirdek (tema modeli, JSON, AUTO cam kararı) gerçek derleyiciyle derlendi ve test edildi. Compose/Android tarafı mevcut proje kalıplarına bakılarak yazıldı ama ilk derlemede küçük hatalar çıkabilir. Hata çıkarsa çıktısını gönder, düzeltelim.

## Derleme (Android Studio veya terminal)

Gereksinimler: **JDK 17 veya üstü** (Gradle 9.5 gerektirir; JDK 11 yetmez), Android SDK (compileSdk 37.2 / platform 37, build-tools), **NDK 25.2.9519653**, CMake (SDK Manager'dan), internet (bağımlılıklar için).

```bash
# Android Studio: projeyi aç → Sync → Build > Build APK
# Terminal:
./gradlew :ZalithLauncher:assembleDebug     # test APK (debug anahtarıyla imzalı)
./gradlew :ZalithLauncher:assembleRelease   # release (aşağıya bak)
```
APK çıktısı: `ZalithLauncher/build/outputs/apk/`. Varsayılan: Universal APK (yalnızca arm64 için `-Darch=arm64`). `gradle clean` gerekmez.

**İmza:** Özel anahtar pakete dahil değildir. Release için `GSG_KEYSTORE=/yol/anahtar.jks`, `GSG_KEY_ALIAS`, `STORE_PASSWORD`, `KEY_PASSWORD` ortam değişkenlerini ver. Verilmezse upstream'in **herkese açık debug anahtarı** (`zalith_launcher_debug.jks`) kullanılır; bu yalnızca test içindir.

## Neler yapıldı

| Alan | Durum |
|---|---|
| Kimlik | Uygulama adı "GSG Launcher", `gsg.real.gsglauncher`, 26.0.1/260001, varsayılan Universal. Kod namespace'i (`com.movtery.zalithlauncher`) JNI uyumu için bilinçli olarak korundu. |
| Logo/ikon | Verilen logo (96×96 WebP) değiştirilmeden kullanıldı: launcher ikonu, adaptif ikon, splash, uygulama içi logo. **Kaynak 96px olduğu için büyük boyutlarda yumuşak görünür; yüksek çözünürlüklü sürümünü gönderirsen değiştiririm.** |
| Tema sistemi | 26 hazır tema, seçim, kullanıcı teması oluşturma, JSON içe/dışa aktarma, silme, varsayılana dönme. Renkler Material 3 şemasına çevrilip tüm ekranlara ve native diyaloglara uygulanır. Tema koyu/açık tercihi yalnızca kullanıcı "sistemi takip et" modundaysa devreye girer. |
| Liquid Glass | Lite / Full / AUTO. Lite: blur yarıçapı 8 ile sınırlı, kenarlık animasyonu yok. Full: kullanıcı blur değeri, neon parlaması, RGB/Chroma animasyonu. AUTO: RAM, bellek sınıfı, SDK, çekirdek sayısı puanı; ilk karar saklanır, ±8 puanlık ölü bölgeyle sürekli mod değiştirmez; pil tasarrufunda geçici Lite. |
| Kenarlıklar | Minimal, Metalik gümüş, RGB/Chroma, Gradyan, Neon, Altın, Buz, Yok. Tema kenarlığını takip eder veya elle seçilir. Animasyon yalnızca çizim aşamasında (yeniden kompozisyon yok). |
| Arka planlar | Mevcut Zalith sistemi MP4/GIF/PNG/JPG/WebP'yi Android dosya seçicisiyle destekliyor (korundu). Eklenen: 4 paketli MP4 (Mavi Olay Ufku, Beyaz Tekillik, Kızıl Ronin, Monokrom Bulutsu) tek dokunuşla uygulanır ve eşleşen temayı seçer. Video varsayılan sessiz; uygulama arka plana geçince/oyun açılınca duraklatılıp **decoder serbest bırakılıyor**, dönüşte güvenle yeniden hazırlanıyor. |
| Dil | Yalnızca **Türkçe ve İngilizce**. Sistem dili Türkçeyse Türkçe, diğer tüm dillerde (ör. Arapça) İngilizce. Diğer diller kaldırıldı. Türkçe çeviri 1.600+ dizenin tamamını kapsıyor (396 eksik dize eklendi; Çin bayram tebrikleri hariç, bunlar yalnızca Çin takviminde gösterilir). Ayarlarda elle seçim de var. |
| Ely.by | Plus'tan uyarlandı: "Sunucu ekle" penceresinde tek dokunuşla Ely.by authlib-injector adresi. |

Ayarlar > Başlatıcı ekranında yeni "GSG" bölümü: tema, cam modu, kenarlık, hazır arka planlar, tema yönetimi.

## Plus özellikleri: gerçek entegrasyon durumu (kaynak koduyla doğrulandı)

Zalith 2.9.3 ana kaynağında zaten var (ayrıca aktarılmadı): Babric, Kopper/Zink, MobileGlues, ekran kaydı, oyun süresi, changelog, mikrofon izni, pelerin altyapısı.
- **Ely.by hesabı:** Plus'ta ayrı bir hesap türü değil, authlib-injector sunucusu + hızlı ekle butonu. Buton aktarıldı. Plus'taki "Ely.by pelerini için çevrimdışı Yggdrasil sunucusu" (`LaunchArgs.kt`) **aktarılmadı** (ana kaynağın başlatma kodu farklı, derleyemeden riskli).
- **Distant Horizons:** Her iki kaynakta da bu isimle kod bulunamadı; **eklenmedi**, olduğu iddia edilmiyor.
- **Plus'ın diğer fark kodu** (oyun içi dosya yöneticisi, "tam log ekranı" vb.): Plus ağacı eski bir Zalith tabanından ayrıldığı için dosya yapısı çok farklı; derleme doğrulaması olmadan toplu aktarım ana launcher'ı bozma riski taşıdığından **aktarılmadı**. Bu işlem derleme yapılabilen ortamda tek tek yapılmalı.
- APK dosyaları gönderilmediği için APK analizi **yapılmadı** (sadece kaynak kod incelendi).

## Testler (gerçekten çalıştırılanlar)

- Saf-Kotlin çekirdek (`gsg/GsgModels|Themes|ThemeJson|GlassResolver`): Kotlin 2.0.21 derleyicisiyle derlendi; testler geçti (26 tema, benzersiz kimlik, JSON gidiş-dönüş, bozuk girdi, AUTO histerezis, Lite blur sınırı). Test sırasında bulunan gerçek bir hata (içe aktarmada accent2 yedek rengi) düzeltildi. Aynı testler `src/test/.../GsgCoreTest.kt` olarak projeye eklendi (`./gradlew :ZalithLauncher:testDebugUnitTest`).
- Çeviriler: XML geçerliliği, yer tutucu (%s/%d), etiket ve kaçış karakteri denetimi geçti.
- **Yapılmadı:** Gradle derlemesi, APK paketleme, imza doğrulama, cihazda çalıştırma, performans ölçümü (akıcılık, bellek, 60/120 Hz).

## Bilinen sorunlar / riskler

- İlk derlemede Compose dosyalarında (`gsg/GsgStyle.kt`, `gsg/GsgAppearanceSection.kt`, `Theme.kt`) küçük derleme hataları olabilir.
- Videolar 1026×576, ~3,8 sn, 30 fps, sesli; döngüde oynar. Ekranı kaplayacak şekilde kırpılır (Zalith'in mevcut ölçeklemesi).
- Çince bayram tebrikleri Türkçe/İngilizceye çevrilmedi (yalnızca Çin yerel ayarında görünür).
- Tema kenarlığı yalnızca `BackgroundCard` kullanan kartlara uygulanır.

## Lisans

GPL-3.0 (`LICENSE`). Upstream ek şartları: değiştirilmiş sürüm adında "ZalithLauncher"/"ZL" geçmemeli (uyuldu: "GSG Launcher"); kullanıcı sözleşmesi/gizlilik metni upstream'e özgüdür ve pakete dahil edilmemiştir. Kaynaklar: ZalithLauncher2 (MovTery ve katkıcılar), ZalithLauncher2Plus (Star1xr). Üçüncü taraf bileşenler için upstream README'deki listeye bakın.


## Güncelleme: Universal APK ve build.sh
Varsayılan artık Universal APK (tüm ABI). `bash build.sh` (Linux/WSL) veya `build.bat` (Windows) tüm gereksinimleri kurup derler. Ayrıntı: BUILD_INSTRUCTIONS.md, TEST_REPORT.md, FEATURE_AUDIT.md.
