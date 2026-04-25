# Contributing to Buildx IDE

Thank you for your interest in contributing to Buildx IDE! This document provides guidelines and instructions for contributing.

## 🎯 How Can I Contribute?

### Reporting Bugs

Before creating bug reports, please check existing issues. When creating a bug report, include:
- A clear, descriptive title
- Steps to reproduce the issue
- Expected behavior vs actual behavior
- Screenshots if applicable
- Device info and Android version

**Example:**
```markdown
**Bug Summary**
Build fails on certain repository structures

**Steps to Reproduce**
1. Open a repo with nested modules
2. Click Build APK
3. See error: "Gradle sync failed"

**Expected:** Build should complete successfully
**Actual:** Build fails with Gradle sync error
```

### Suggesting Features

Feature suggestions are welcome! Please provide:
- A clear, descriptive title
- Detailed description of the proposed functionality
- Use cases and examples
- Any relevant mockups or diagrams

### Pull Requests

1. Fork the repository
2. Create a branch from `main`:
   ```bash
   git checkout -b feature/your-feature-name
   ```
3. Make your changes
4. Commit with clear messages:
   ```bash
   git commit -m "feat: add dark mode toggle"
   ```
5. Push to your fork:
   ```bash
   git push origin feature/your-feature-name
   ```
6. Open a Pull Request

## 📋 Pull Request Guidelines

### Commit Message Convention

We follow [Conventional Commits](https://www.conventionalcommits.org/):

- `feat:` - New features
- `fix:` - Bug fixes
- `docs:` - Documentation changes
- `style:` - Code style changes (formatting, etc.)
- `refactor:` - Code refactoring
- `test:` - Test additions/changes
- `chore:` - Build/config changes

**Examples:**
```
feat: add syntax highlighting for Kotlin files
fix: resolve OAuth redirect issue on Android 14
docs: update README with setup instructions
refactor: simplify AuthViewModel logic
```

### Code Style

- Follow [Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html)
- Use meaningful variable and function names
- Add comments for complex logic
- Keep functions small and focused
- Write tests for new features

### PR Checklist

Before submitting your PR, ensure:
- [ ] Code compiles without errors
- [ ] Tests pass (if applicable)
- [ ] Code follows project style guidelines
- [ ] Commit messages follow convention
- [ ] PR description explains changes clearly

## 🏗 Development Setup

1. **Clone your fork:**
   ```bash
   git clone https://github.com/YOUR_USERNAME/buildx-ide.git
   cd buildx-ide
   ```

2. **Open in Android Studio**

3. **Set up local.properties:**
   ```properties
   GITHUB_CLIENT_ID=your_test_client_id
   GITHUB_CLIENT_SECRET=your_test_client_secret
   ```

4. **Build and run:**
   ```bash
   ./gradlew assembleDebug
   ```

## 📚 Architecture Overview

Buildx IDE follows **Clean Architecture** with **MVVM** pattern:

```
┌─────────────────────────────────────┐
│           UI Layer                  │
│  (Composables, ViewModels, State)   │
├─────────────────────────────────────┤
│        Domain Layer (Optional)      │
│     (Use Cases, Domain Models)      │
├─────────────────────────────────────┤
│          Data Layer                 │
│  (Repositories, APIs, Database)     │
└─────────────────────────────────────┘
```

### Key Packages

- `ui/` - Screens, ViewModels, Theme, Navigation
- `data/remote/` - GitHub API integration
- `data/local/` - Room database
- `data/repository/` - Business logic
- `di/` - Dependency injection (Hilt)

## 🔍 Areas Needing Contribution

- [ ] Sora Editor integration for better code editing
- [ ] File tree navigation
- [ ] Syntax highlighting improvements
- [ ] Build log streaming
- [ ] APK installation automation
- [ ] Multi-repo support
- [ ] Plugin system
- [ ] Unit tests
- [ ] UI tests

## 💬 Questions?

- Use [GitHub Discussions](https://github.com/buildxide/buildx-ide/discussions) for questions
- Check existing issues for similar topics
- Join our community (link TBD)

## 📜 License

By contributing, you agree that your contributions will be licensed under the MIT License.

---

Thank you for helping make Buildx IDE better! 🚀
