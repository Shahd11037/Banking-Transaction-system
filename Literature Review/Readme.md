## 2. Literature Review

### 2.1. Overview of Existing Banking Systems

Banking systems have evolved from traditional branch-based services into digital platforms that allow customers to manage their financial activities electronically. Modern banking applications generally provide essential services such as account management, balance inquiries, deposits, withdrawals, fund transfers, and transaction history.

Small banking systems and simplified banking applications focus on providing these core operations while maintaining accuracy, security, and ease of use. Although they may not offer the extensive services available in large commercial banking platforms, they still require reliable transaction processing and proper account management.

Online banking systems extend these capabilities by allowing customers to access financial services through websites and mobile applications without visiting a physical branch. These systems rely on digital infrastructure to process transactions, retrieve account information, and communicate with other financial services.

In Egypt, the development of digital financial services has been recognized as an important factor in improving financial inclusion and expanding access to financial activities. The World Bank's Egypt Digital Economy Country Assessment discusses the opportunities and challenges associated with digital financial services, including digital payments, electronic identification, data protection, and open banking [1].

Based on these concepts, a banking transaction system should prioritize:
- Accurate processing of deposits and withdrawals.
- Reliable account balance management.
- Secure access to customer information.
- Consistent transaction records.
- Clear communication of transaction results.

These principles provide a foundation for designing and implementing a reliable banking application.

#### 2.1.1. Security Requirements in Banking Systems

Security is a fundamental requirement in banking systems because these applications handle sensitive customer information and financial transactions. Protecting user accounts and preventing unauthorized access are essential for maintaining customer trust and ensuring the integrity of financial operations.

Several security mechanisms can be implemented to improve banking system protection:
- **Password Encryption and Protection:** User passwords should never be stored as plain text. Instead, secure password hashing algorithms with unique salts should be used to protect credentials against unauthorized access and password attacks.
- **Account Lockout:** The system should temporarily lock or restrict an account after a predefined number of consecutive failed login attempts. This helps reduce the risk of brute-force attacks and unauthorized account access.
- **Transaction Auditing and Logging:** Important activities, including successful and failed login attempts, deposits, withdrawals, and transfers, should be recorded in audit logs. These records help track user activities, identify suspicious behavior, and investigate potential security incidents.
- **Access Control:** The system should ensure that users can only access the accounts and operations they are authorized to use.

These security measures contribute to the confidentiality, integrity, and accountability of banking systems. Research on online banking authentication highlights the importance of protecting credentials and strengthening authentication mechanisms against evolving cyber threats [6]. Additionally, financial institution security guidance emphasizes account lockout policies, password protection, and transaction monitoring as important security controls [7].

---

### 2.2. Selection of Programming Technologies: Java and Spring Boot

#### Java

Java was selected as the primary programming language for developing the banking transaction system because of its object-oriented programming capabilities, portability, strong type system, and extensive standard libraries.

Java supports important software development principles, including encapsulation, inheritance, abstraction, and polymorphism. These principles help organize banking-related entities and operations into manageable classes, making the application easier to maintain and extend.

Java also runs on the Java Virtual Machine (JVM), allowing compiled applications to operate across different platforms that support the JVM.

These characteristics make Java a suitable choice for developing structured applications that involve multiple interacting components and business operations [2].

#### Spring Boot

Spring Boot is a framework built on top of the Spring ecosystem that simplifies the development of Java applications. It provides features such as automatic configuration, dependency management through starter packages, and embedded web servers.

For banking applications that require a web-based backend or RESTful APIs, Spring Boot can simplify the development of services responsible for handling customer requests, processing transactions, and communicating with databases.

Its auto-configuration capabilities reduce the amount of manual configuration required, while its modular structure supports the development of maintainable applications [3].

Therefore, Java provides the programming foundation, while Spring Boot can provide the application framework and infrastructure needed for developing and expanding a banking system.

---

### 2.3. Software Testing Technologies

Software testing is an essential part of software development, particularly in financial applications where incorrect behavior can affect account balances and transaction records.

Different testing approaches are used to verify application functionality at different levels. This project involved both User Interface (UI) automation testing and Application Programming Interface (API) testing.

#### 2.3.1. Selenium – User Interface Automation Testing

Selenium is an open-source browser automation tool used to automate interactions with web applications. Selenium WebDriver allows testers to control browsers programmatically and simulate real user actions, such as clicking buttons, entering information, navigating between pages, and validating displayed results [4].

Selenium was selected for UI automation because it provides:
- Support for major web browsers.
- Integration with Java.
- Automation of real user interactions.
- Support for reusable automation frameworks.
- Compatibility with testing frameworks such as TestNG.

In this project, Selenium WebDriver was used with Java and TestNG to automate functional test scenarios on the DemoBlaze e-commerce website.

The automation framework followed the Page Object Model (POM) design pattern, which separates page-specific elements and actions from test logic. This improves code reusability and maintainability.

TestNG annotations were used to organize test execution and manage the test lifecycle. A TestNG XML suite was also created to execute multiple test classes together.

Additionally, an Extent Reports integration was implemented to generate HTML execution reports containing test statuses, execution logs, and screenshots of failed tests.

The implemented automation covered authentication, product browsing, shopping cart operations, and checkout scenarios.

#### 2.3.2. Postman – API Testing

Postman is a platform used to develop, send, inspect, and test API requests. It allows testers to interact directly with application endpoints, configure request methods, headers, parameters, and request bodies, and examine the responses returned by the server.

Postman also supports automated API assertions through JavaScript test scripts, allowing testers to validate response status codes, response data, and expected API behavior [5].

Postman was selected because it provides:
- Support for HTTP methods such as GET, POST, PUT, PATCH, and DELETE.
- Response inspection and validation.
- JavaScript-based test scripts.
- Environment and collection variables.
- Collection Runner for executing multiple requests.
- Support for both positive and negative test scenarios.

For the API testing component of this project, Postman was used to test the Trello API.

A total of 59 API requests were designed, covering three main functional areas:

1. **Board Management**
   - Creating and managing boards.
   - Retrieving board information.
   - Updating board properties.
   - Deleting boards.
   - Validating invalid and unsuccessful requests.

2. **List Management**
   - Creating lists within boards.
   - Retrieving list information.
   - Updating list details.
   - Archiving or managing lists.
   - Testing invalid inputs and unsuccessful operations.

3. **Card Management**
   - Creating cards within lists.
   - Retrieving card information.
   - Updating card details.
   - Moving cards between lists.
   - Deleting cards.
   - Testing invalid and negative scenarios.

Both positive and negative test cases were included to verify successful API operations and the handling of invalid inputs or requests.

This provided practical experience in API validation, request organization, response analysis, and functional testing.

---

### 2.4. Summary

The reviewed technologies and testing approaches provide a foundation for developing and evaluating software applications.

Java offers an object-oriented and portable programming environment, while Spring Boot provides additional capabilities for building Java-based web applications and services. Selenium and TestNG support automated functional testing at the user interface level, while Postman provides tools for validating API behavior independently of the user interface.

Combining these technologies and testing approaches contributes to better software quality, improved maintainability, and more reliable application behavior.

---

### References

- **[1]** World Bank. (2021). *Egypt Digital Economy Country Assessment*. World Bank Group. <https://thedocs.worldbank.org/en/doc/b7a35868206ace761909f9bd2daa1f91-0200022021/original/Digital-Economy-Country-Assessment-May-26-Final.pdf>
- **[2]** Oracle. *The Java Language Specification, Java SE 21 Edition*. <https://docs.oracle.com/javase/specs/jls/se21/html/>
- **[3]** Spring. *Spring Boot Reference Documentation*. <https://docs.spring.io/spring-boot/reference/>
- **[4]** Selenium Project. *Selenium WebDriver Documentation*. <https://www.selenium.dev/documentation/webdriver/>
- **[5]** Postman. *Write Scripts to Test API Response Data*. <https://learning.postman.com/docs/tests-and-scripts/write-scripts/test-scripts/>
- **[6]** Kanaker, H. (2023). Online Banking User Authentication Methods: A Systematic Literature Review. *IEEE Access*. <https://doi.org/10.1109/ACCESS.2023.3346045>
- **[7]** Federal Financial Institutions Examination Council (FFIEC). (2021). *Authentication and Access to Financial Institution Services and Systems*. Official guidance.
- **[8]** Secure Online Banking Authentication System Using Time Bound Password. (2024). *2024 IEEE International Conference on Computing, Power and Communication Technologies*. <https://doi.org/10.1109/IC2PCT60090.2024.10486295>
