# SkillForge


# Architecture

The project follows a feature-based multi-module architecture with clean separation of responsibilities.

```text
SkillForge
│
├── app
│
├── coreNetwork
│
├── coreTheme
│
├── features
│   ├── home
│   │   ├── presentation
│   │   ├── navigation
│   │   └── components
│   │
│   ├── course
│   │   ├── presentation
│   │   ├── navigation
│   │   └── components
│   │
│   ├── lesson
│   │   ├── navigation
│   │   └── components
│   │
│   └── utils
│
└── navigation
```


---

---

# AI Usage

This project was developed with the assistance of AI tools while ensuring all generated code was reviewed, tested, and adapted before being integrated.

## AI Tools Used

* Claude
* ChatGPT

---

## Example Prompts

### Prompt 1

> Build reusable Jetpack Compose UI components for the provided Skillforge design. Keep the implementation modular, responsive, and close to the reference design while following Material 3 guidelines.


---

## What AI Got Right

AI significantly accelerated UI development by helping generate reusable Jetpack Compose components and suggesting a scalable project architecture. It also helped design the networking layer using Ktor, implement dependency injection with Koin, and improve overall code organization.

---

## What AI Got Wrong

Some generated dependency versions caused Kotlin compatibility and Gradle build issues, and an initial Ktor serialization setup did not correctly handle the API response. I resolved these issues by selecting stable dependency versions, configuring Kotlin Serialization properly, and validating the networking implementation through testing.

---

# Author

**Amit Kundu**

Android Developer

GitHub: https://github.com/Amit-Kundu-io
