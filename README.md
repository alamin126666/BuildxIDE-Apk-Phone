# 🔨 Buildx IDE

**Build Android Apps on Your Phone**

Buildx IDE is a mobile-first Integrated Development Environment (IDE) for Android that allows you to write code, manage files, and build APKs directly from your phone using GitHub Actions.

## ✨ Features

- 📱 **Mobile Code Editor** - Write and edit code on your phone with syntax highlighting
- 🔗 **GitHub Integration** - Seamlessly sync your code with GitHub repositories
- 🚀 **GitHub Actions Build** - Build APKs in the cloud with a single tap
- 📦 **Direct APK Download** - Download and install built APKs directly on your device
- 🔐 **Secure Authentication** - OAuth 2.0 and Personal Access Token support
- 🎨 **Material Design 3** - Beautiful, modern UI with GitHub-inspired dark theme

## 🏗 Architecture

```
┌─────────────────┐
│   Buildx IDE    │
│   (Android App) │
└────────┬────────┘
         │
         │ GitHub API
         │ (OAuth/PAT)
         ▼
┌─────────────────┐
│   GitHub Repo   │
│   - Source Code │
│   - Workflows   │
└────────┬────────┘
         │
         │ GitHub Actions
         │ (workflow_dispatch)
         ▼
┌─────────────────┐
│  GitHub Actions │
│   - Gradle Build│
│   - APK Output  │
└────────┬────────┘
         │
         │ Artifact Download
         ▼
┌─────────────────┐
│   APK File      │
│   (Install)     │
└─────────────────┘
```

## 🚀 Getting Started

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK 35
- GitHub account with OAuth app or Personal Access Token

### Setup Instructions

1. **Clone the repository**
   ```bash
   git clone https://github.com/your-username/buildx-ide.git
   cd buildx-ide
   ```

2. **Configure GitHub OAuth** (Optional but recommended)
   - Go to GitHub Settings > Developer Settings > OAuth Apps
   - Create a new OAuth app with:
     - Application name: Buildx IDE
     - Homepage URL: `https://github.com/your-username/buildx-ide`
     - Authorization callback URL: `buildxide://oauth/callback`
   - Copy the Client ID and Client Secret

3. **Set up credentials**
   - Create `local.properties` in the project root:
     ```properties
     GITHUB_CLIENT_ID=your_client_id_here
     GITHUB_CLIENT_SECRET=your_client_secret_here
     ```

4. **Build and run**
   ```bash
   ./gradlew assembleDebug
   ```

## 📁 Project Structure

```
buildx-ide/
├── app/
│   ├── src/main/
│   │   ├── java/com/buildxide/
│   │   │   ├── data/
│   │   │   │   ├── local/          # Room database, DAOs, Entities
│   │   │   │   ├── remote/         # Retrofit APIs, Models
│   │   │   │   └── repository/     # Data repositories
│   │   │   ├── di/                 # Hilt dependency injection
│   │   │   ├── ui/
│   │   │   │   ├── screens/        # Compose screens
│   │   │   │   ├── theme/          # Material 3 theme
│   │   │   │   ├── navigation/     # Navigation setup
│   │   │   │   └── viewmodel/      # ViewModels
│   │   │   └── BuildxApplication.kt
│   │   ├── res/
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── .github/
│   └── workflows/
│       ├── build.yml               # APK build workflow
│       └── test.yml                # Test workflow
├── gradle/
│   ├── wrapper/
│   └── libs.versions.toml
└── README.md
```

## 🔑 Authentication

Buildx IDE supports two authentication methods:

### OAuth 2.0 (Recommended)
1. Click "Continue with GitHub"
2. Authorize the app
3. Get redirected back with access token

### Personal Access Token
1. Generate a token at [github.com/settings/tokens](https://github.com/settings/tokens)
2. Required scopes: `repo`, `workflow`
3. Enter the token in the app

## 🛠 Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **Architecture**: MVVM + Clean Architecture
- **DI**: Hilt
- **Networking**: Retrofit + OkHttp
- **Database**: Room
- **Auth**: AppAuth (OAuth 2.0)
- **Build**: Gradle (Kotlin DSL)

## 📄 License

MIT License - see [LICENSE](LICENSE) for details.

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the project
2. Create your feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📞 Support

- Report bugs: [GitHub Issues](https://github.com/buildxide/buildx-ide/issues)
- Discussions: [GitHub Discussions](https://github.com/buildxide/buildx-ide/discussions)

---

Built with ❤️ for mobile developers everywhere
