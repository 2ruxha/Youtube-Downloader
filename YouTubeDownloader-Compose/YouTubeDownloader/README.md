# YouTube Downloader (Compose for Desktop)

Kotlin + Compose for Desktop (Material 3) 기반의 유튜브 영상/오디오 다운로더입니다.

## 1. 로컬(IntelliJ IDEA)에서 바로 실행하기
1. `yt-dlp`와 `ffmpeg` 설치
   - **Windows:** `winget install yt-dlp.yt-dlp` 및 `winget install Gyan.FFmpeg`
   - **macOS:** `brew install yt-dlp ffmpeg`
2. IntelliJ IDEA에서 이 프로젝트 폴더 열기
3. Gradle 동기화 완료 후 `src/main/kotlin/Main.kt`의 `main()` 함수 실행
4. 다운로드된 파일은 `사용자 홈/Downloads/YouTubeDownloader` 폴더에 저장됩니다.

## 2. GitHub Actions로 .exe / .dmg 자동 빌드하기
1. GitHub에 새 저장소(Repository)를 만들고 이 폴더를 푸시합니다.
   ```bash
   git init
   git add .
   git commit -m "Initial commit"
   git branch -M main
   git remote add origin https://github.com/내아이디/저장소이름.git
   git push -u origin main
   ```
2. 버전 태그를 푸시하면 자동으로 Windows(`.exe`, `.msi`)와 macOS(`.dmg`) 설치 파일이 빌드되어 **Releases** 탭에 올라갑니다.
   ```bash
   git tag v1.0.0
   git push origin v1.0.0
   ```
