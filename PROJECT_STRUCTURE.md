# Proje yapısı
- `ZalithLauncher/` ana uygulama (namespace `com.movtery.zalithlauncher`, applicationId `gsg.real.gsglauncher`)
  - `.../gsg/` GSG katmanı: GsgModels, GsgThemes (26 tema), GsgThemeJson, GsgGlassResolver (AUTO/LITE/FULL), GsgStyle (kenarlık/renk şeması), GsgUserThemes, GsgAppearanceSection (ayar arayüzü)
  - `assets/gsg_wallpapers/` 4 MP4 duvar kağıdı
  - `res/values`, `res/values-tr` yalnızca İngilizce + Türkçe
- `LWJGL/`, `LayerController/`, `ColorPicker/`, `CardGrid/`, `Terracotta/`, `InputMap/`, `Guide/`, `PetLib/` (Rust, cargo-ndk)
- `build.sh`, `build.bat`, `README_TR.md`, bu belgeler
