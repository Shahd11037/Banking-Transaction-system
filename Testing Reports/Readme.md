\<div align="center">\
&#x20;   \
\# 🏦 Breakpoint Bank — Testing Reports\
\
\</div>\
\
\<a id="top">\</a>\
\
\<div align="center">\
\
\<img src="https\://capsule-render.vercel.app/api?type=waving&color=0:1F4E79,50:2E6B30,100:5B2C83&height=220&section=header&text=DEPI%20Testing%20Project&fontSize=48&fontColor=ffffff&animation=fadeIn&fontAlignY=36&desc=Manual%20%E2%80%A2%20Automation%20%E2%80%A2%20API%20Testing&descAlignY=58&descSize=18" width="100%" alt="DEPI Testing Project"/>\
\
\<img src="https\://readme-typing-svg.demolab.com?font=Fira+Code&size=20&duration=3000&pause=800&color=2E6B30&center=true&vCenter=true&width=650&lines=199+Test+Cases+%F0%9F%A7%AA;190+Passed+%E2%9C%85+%7C+9+Failed+%E2%9D%8C;Demo+Web+Shop+%E2%80%A2+DemoBlaze+%E2%80%A2+Trello+API" alt="Project highlights"/>\
\
\<br/>\
\
![Java]\(https\://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)\
![Selenium]\(https\://img.shields.io/badge/Selenium-43B02A?style=for-the-badge&logo=selenium&logoColor=white)\
![TestNG]\(https\://img.shields.io/badge/TestNG-2E6B30?style=for-the-badge)\
![Maven]\(https\://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)\
![Postman]\(https\://img.shields.io/badge/Postman-FF6C37?style=for-the-badge&logo=postman&logoColor=white)\
![Jira]\(https\://img.shields.io/badge/Jira-0052CC?style=for-the-badge&logo=jira&logoColor=white)\
\
![Total]\(https\://img.shields.io/badge/Test_Cases-199-1F2A44?style=flat-square)\
![Passed]\(https\://img.shields.io/badge/Passed-190-2E6B30?style=flat-square)\
![Failed]\(https\://img.shields.io/badge/Failed-9-C00000?style=flat-square)\
![Rate]\(https\://img.shields.io/badge/Pass_Rate-95.5%25-5B2C83?style=flat-square)\
\
\*\*[📖 Overview]\(#overview)\*\* ◆ \*\*[📊 Dashboard]\(#dashboard)\*\* ◆ \*\*[🟦 Manual]\(#manual)\*\* ◆ \*\*[🟩 Automation]\(#automation)\*\* ◆ \*\*[🟪 API]\(#api)\*\* ◆ \*\*[🐞 Bugs]\(#bugs)\*\* ◆ \*\*[👥 Team]\(#team)\*\*\
\
\</div>\
\
\---\
\
\<a id="overview">\</a>\
\
\## 📖 Overview\
\
\> [!NOTE]\
\> Final project for \*\*DEPI\*\*, covering three testing approaches, each applied to a different application to evaluate functionality, reliability and behavior.\
\
\`\`\`mermaid\
flowchart LR\
&#x20;   A([📝 Test Planning]) --> B([🧩 Test Design])\
&#x20;   B --> C{⚙️ Execution}\
&#x20;   C --> D[🟦 Manual\<br/>Demo Web Shop]\
&#x20;   C --> E[🟩 Automation\<br/>DemoBlaze]\
&#x20;   C --> F[🟪 API\<br/>Trello]\
&#x20;   D --> G([🐞 Bug Reporting])\
&#x20;   E --> H([📊 Summary Report])\
&#x20;   F --> H\
&#x20;   G --> H\
&#x20;   classDef man fill:#1F4E79,color:#fff,stroke:#1F4E79\
&#x20;   classDef auto fill:#2E6B30,color:#fff,stroke:#2E6B30\
&#x20;   classDef api fill:#5B2C83,color:#fff,stroke:#5B2C83\
&#x20;   class D man\
&#x20;   class E auto\
&#x20;   class F api\
\`\`\`\
\
\---\
\
\<a id="dashboard">\</a>\
\
\## 📊 Dashboard\
\
\<div align="center">\
\
\<table>\
\<tr>\
\<td align="center" width="33%">\
\<h3>🟦 Manual\</h3>\
\<b>Demo Web Shop\</b>\<br/>Jira\<br/>\
\<h1>139\</h1>\
✅ 130 \&nbsp;|\&nbsp; ❌ 9\
\</td>\
\<td align="center" width="33%">\
\<h3>🟩 Automation\</h3>\
\<b>DemoBlaze\</b>\<br/>Selenium + TestNG\<br/>\
\<h1>28\</h1>\
✅ 28 \&nbsp;|\&nbsp; ❌ 0\
\</td>\
\<td align="center" width="33%">\
\<h3>🟪 API\</h3>\
\<b>Trello API\</b>\<br/>Postman\<br/>\
\<h1>32\</h1>\
✅ 32 \&nbsp;|\&nbsp; ❌ 0\
\</td>\
\</tr>\
\</table>\
\
\</div>\
\
\`\`\`mermaid\
pie showData\
&#x20;   title Test Results\
&#x20;   "Passed" : 190\
&#x20;   "Failed" : 9\
\`\`\`\
\
\`\`\`mermaid\
pie showData\
&#x20;   title Test Cases per Type\
&#x20;   "Manual" : 139\
&#x20;   "API" : 32\
&#x20;   "Automation" : 28\
\`\`\`\
\
\---\
\
\<a id="manual">\</a>\
\
\## 🟦 Manual Testing: Demo Web Shop\
\
\| 👤 Tester | 📦 Module | Total | ✅ | ❌ |\
\|:--|:--|:-:|:-:|:-:|\
\| Mustafa Mohamed | Product Discovery & Catalog | 25 | 24 | 1 |\
\| Mustafa Mohamed | Navigation, Newsletter & Address Management | 36 | 32 | 4 |\
\| Mariam Ayman | Authentication & Customer Profile | 27 | 27 | 0 |\
\| Jody Ahmed | Shopping Cart & Wishlist | 15 | 13 | 2 |\
\| Shahd Hussien | Checkout & Order Management | 24 | 22 | 2 |\
\| Rewan Khaled | Customer Engagement & Product Interactions | 12 | 12 | 0 |\
\| \*\*Total\*\* | | \*\*139\*\* | \*\*130\*\* | \*\*9\*\* |\
\
\<details>\
\<summary>\<b>🔍 Click to explore the covered features\</b>\</summary>\
\<br/>\
\
\| Module | Features |\
\|:--|:--|\
\| 🛍️ Product Discovery & Catalog | Categories, Filtering & Sorting, Product Details, Search |\
\| 🔐 Authentication & Customer Profile | Registration, Login & Logout, User Profile, Change Password |\
\| 🛒 Shopping Cart & Wishlist | Add, Update Quantity, Calculations, Remove, Wishlist |\
\| 💳 Checkout & Order Management | Billing, Shipping, Payment, Confirmation, Order History |\
\| ⭐ Customer Engagement | Reviews, Ratings, Comparison, Email a Friend |\
\| 🧭 Navigation, Newsletter & Address | Menus, Header & Footer, UI Consistency, Newsletter, Addresses |\
\
\</details>\
\
\---\
\
\<a id="automation">\</a>\
\
\## 🟩 Automation Testing: DemoBlaze\
\
\`\`\`mermaid\
flowchart LR\
&#x20;   T[🧪 TestNG Tests] --> P[📄 Page Objects]\
&#x20;   P --> W[🤖 Selenium WebDriver]\
&#x20;   W --> S[🌐 DemoBlaze]\
&#x20;   classDef g fill:#2E6B30,color:#fff,stroke:#1d4620\
&#x20;   class T,P,W,S g\
\`\`\`\
\
\| 🧩 Suite | Test IDs | Count | 👤 Owner | Status |\
\|:--|:--|:-:|:--|:-:|\
\| Sign Up | AUTH-01 → 05 | 5 | Rewan Khaled | ✅ |\
\| Login & Logout | AUTH-06 → 10 | 5 | Mariam Ayman | ✅ |\
\| Home Page & Categories | PROD-01 → 05 | 5 | Mustafa Mohamed | ✅ |\
\| Product Details | PROD-08 | 1 | Shahd Hussien | ✅ |\
\| Shopping Cart | CART-02 → 07 | 6 | Jody Ahmed | ✅ |\
\| Checkout / Place Order | ORDER-01 → 06 | 6 | Shahd Hussien | ✅ |\
\
\---\
\
\<a id="api">\</a>\
\
\## 🟪 API Testing: Trello\
\
\`\`\`mermaid\
flowchart TD\
&#x20;   API{{🔌 Trello API}} --> B[📋 Board\<br/>9 tests]\
&#x20;   API --> L[🗂️ List\<br/>6 tests]\
&#x20;   API --> C[🃏 Card\<br/>17 tests]\
&#x20;   classDef p fill:#5B2C83,color:#fff,stroke:#3d1d59\
&#x20;   class API,B,L,C p\
\`\`\`\
\
\> [!TIP]\
\> The collection covers both \*\*positive\*\* and \*\*negative\*\* scenarios, validating status codes, response data and error handling.\
\
\---\
\
\<a id="bugs">\</a>\
\
\## 🐞 Bug Summary\
\
\<div align="center">\
\
![Critical]\(https\://img.shields.io/badge/Critical-0-lightgrey?style=for-the-badge)\
![High]\(https\://img.shields.io/badge/High-0-lightgrey?style=for-the-badge)\
![Medium]\(https\://img.shields.io/badge/Medium-3-orange?style=for-the-badge)\
![Low]\(https\://img.shields.io/badge/Low-6-yellow?style=for-the-badge)\
\
\</div>\
\
\<details>\
\<summary>\<b>🪲 Click to view all 9 bugs (marked Done in Jira)\</b>\</summary>\
\<br/>\
\
\| ID | Title | Severity | Reported By |\
\|:-:|:--|:-:|:--|\
\| BUG-001 | Billing/shipping name fields accept numbers and special characters | 🟡 Low | Shahd Hussien |\
\| BUG-002 | Card holder name accepts numbers and special characters | 🟡 Low | Shahd Hussien |\
\| BUG-003 | Internal error page when searching for a script tag | 🟠 Medium | Mustafa Mohamed |\
\| BUG-004 | Newsletter accepts an already subscribed email | 🟡 Low | Mustafa Mohamed |\
\| BUG-005 | Newsletter accepts email with leading/trailing spaces | 🟡 Low | Mustafa Mohamed |\
\| BUG-006 | Phone number field accepts letters | 🟡 Low | Mustafa Mohamed |\
\| BUG-007 | Zip / postal code field accepts letters | 🟡 Low | Mustafa Mohamed |\
\| BUG-008 | Cart counter shows 0 after returning to home page | 🟠 Medium | Jody Ahmed |\
\| BUG-009 | "Add to wishlist" button missing on some products | 🟠 Medium | Jody Ahmed |\
\
\</details>\
\
\---\
\
\## 🛠️ Test Environment\
\
\| 💻 OS | 🌐 Browsers | ☕ Language | ⚙️ Framework | 📮 API Tool |\
\|:-:|:-:|:-:|:-:|:-:|\
\| Windows 11 | Chrome, Edge | Java | Selenium + TestNG | Postman |\
\
\## 🗓️ Timeline (2026)\
\
\| 📌 Activity | 📅 Date |\
\|:--|:--|\
\| Test planning and test case design | Oct 12 |\
\| Automation script development and execution | Oct 26 |\
\| Manual test execution | Oct 27 – Dec 4 |\
\| API request and test script development | Nov 5 |\
\| Defect documentation and final reporting | Dec 4 |\
\
\---\
\
\## 🚀 Getting Started\
\
\<details open>\
\<summary>\<b>🟩 Run the Selenium tests\</b>\</summary>\
\
\`\`\`bash\
git clone \<REPOSITORY_URL>\
cd \<PROJECT_FOLDER>\
mvn clean test\
\`\`\`\
\
\</details>\
\
\<details>\
\<summary>\<b>🟪 Run the Postman collection\</b>\</summary>\
\
1\. Open \*\*Postman\*\* and click \*\*Import\*\*.\
2\. Import the collection and environment files.\
3\. Add your own Trello \*\*API key\*\* and \*\*token\*\* to the environment variables.\
4\. Open the \*\*Collection Runner\*\* and click \*\*Run\*\*.\
\
\</details>\
\
\> [!WARNING]\
\> Never commit real API keys or tokens to the repository.\
\
\---\
\
\<a id="team">\</a>\
\
\## 👥 Dream Team\
\
\<div align="center">\
\
\<table>\
\<tr>\
\<td align="center" width="20%">\<h1>🧭\</h1>\<b>Mustafa Mohamed\</b>\<br/>\<sub>🟦 Catalog & Navigation (61)\<br/>🟩 Home Page (5)\</sub>\</td>\
\<td align="center" width="20%">\<h1>🔐\</h1>\<b>Mariam Ayman\</b>\<br/>\<sub>🟦 Authentication (27)\<br/>🟩 Login & Logout (5)\</sub>\</td>\
\<td align="center" width="20%">\<h1>⭐\</h1>\<b>Rewan Khaled\</b>\<br/>\<sub>🟦 Engagement (12)\<br/>🟩 Sign Up (5)\</sub>\</td>\
\<td align="center" width="20%">\<h1>🛒\</h1>\<b>Jody Ahmed\</b>\<br/>\<sub>🟦 Cart & Wishlist (15)\<br/>🟩 Cart (6)\</sub>\</td>\
\<td align="center" width="20%">\<h1>💳\</h1>\<b>Shahd Hussien\</b>\<br/>\<sub>🟦 Checkout (24)\<br/>🟩 Product & Checkout (7)\</sub>\</td>\
\</tr>\
\</table>\
\
\</div>\
\
\---\
\
\## 🎯 Recommendations\
\
\- [ ] Retest the 9 fixed defects and attach the evidence\
\- [ ] Add input validation for name, card holder, phone, postal code and newsletter email fields\
\- [ ] Keep the failed scenarios in the regression suite\
\
\<div align="center">\
\
\*\*[⬆️ Back to Top]\(#top)\*\*\
\
\### ⭐ If you like this project, give it a star! ⭐\
\
\<img src="https\://capsule-render.vercel.app/api?type=waving&color=0:5B2C83,50:2E6B30,100:1F4E79&height=120&section=footer" width="100%" alt="footer"/>\
\
\</div>
\
