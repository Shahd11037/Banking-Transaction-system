<div align="center">
    
# 🏦 Breakpoint Bank — Testing Reports

</div>

<a id="top"></a>

<div align="center">

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:1F4E79,50:2E6B30,100:5B2C83&height=220&section=header&text=DEPI%20Testing%20Project&fontSize=48&fontColor=ffffff&animation=fadeIn&fontAlignY=36&desc=Manual%20%E2%80%A2%20Automation%20%E2%80%A2%20API%20Testing&descAlignY=58&descSize=18" width="100%" alt="DEPI Testing Project"/>

<img src="https://readme-typing-svg.demolab.com?font=Fira+Code&size=20&duration=3000&pause=800&color=2E6B30&center=true&vCenter=true&width=650&lines=199+Test+Cases+%F0%9F%A7%AA;190+Passed+%E2%9C%85+%7C+9+Failed+%E2%9D%8C;Demo+Web+Shop+%E2%80%A2+DemoBlaze+%E2%80%A2+Trello+API" alt="Project highlights"/>

<br/>

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Selenium](https://img.shields.io/badge/Selenium-43B02A?style=for-the-badge&logo=selenium&logoColor=white)
![TestNG](https://img.shields.io/badge/TestNG-2E6B30?style=for-the-badge)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Postman](https://img.shields.io/badge/Postman-FF6C37?style=for-the-badge&logo=postman&logoColor=white)
![Jira](https://img.shields.io/badge/Jira-0052CC?style=for-the-badge&logo=jira&logoColor=white)

![Total](https://img.shields.io/badge/Test_Cases-199-1F2A44?style=flat-square)
![Passed](https://img.shields.io/badge/Passed-190-2E6B30?style=flat-square)
![Failed](https://img.shields.io/badge/Failed-9-C00000?style=flat-square)
![Rate](https://img.shields.io/badge/Pass_Rate-95.5%25-5B2C83?style=flat-square)

**[📖 Overview](#overview)** ◆ **[📊 Dashboard](#dashboard)** ◆ **[🟦 Manual](#manual)** ◆ **[🟩 Automation](#automation)** ◆ **[🟪 API](#api)** ◆ **[🐞 Bugs](#bugs)** ◆ **[👥 Team](#team)**

</div>

---

<a id="overview"></a>

## 📖 Overview

> [!NOTE]
> Final project for **DEPI**, covering three testing approaches, each applied to a different application to evaluate functionality, reliability and behavior.

```mermaid
flowchart LR
    A([📝 Test Planning]) --> B([🧩 Test Design])
    B --> C{⚙️ Execution}
    C --> D[🟦 Manual<br/>Demo Web Shop]
    C --> E[🟩 Automation<br/>DemoBlaze]
    C --> F[🟪 API<br/>Trello]
    D --> G([🐞 Bug Reporting])
    E --> H([📊 Summary Report])
    F --> H
    G --> H
    classDef man fill:#1F4E79,color:#fff,stroke:#1F4E79
    classDef auto fill:#2E6B30,color:#fff,stroke:#2E6B30
    classDef api fill:#5B2C83,color:#fff,stroke:#5B2C83
    class D man
    class E auto
    class F api
