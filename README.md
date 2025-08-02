# Currency Converter App

An Android app to convert currencies using real-time exchange rates. Built with **MVVM architecture** and **Clean Architecture** principles for scalability, testability, and maintainability.

## Features
- Fetches and caches currency data locally using Room database.
- Converts amounts between different currencies.
- Uses Retrofit for network communication.
- Coroutine-based asynchronous operations.
- Dependency Injection with Hilt.
- Supports unit testing.

## Architecture Overview
- **Domain Layer:** Contains business logic, domain models, repository interfaces, and use cases.
- **Data Layer:** Manages data sources including local database (Room), remote API (Retrofit), and data mapping.
- **Presentation Layer:** UI components and ViewModels using AndroidX Lifecycle and LiveData.

## Key Libraries
| Purpose           | Library / Version          |
|-------------------|---------------------------|
| Dependency Injection | Hilt                    |
| Networking        | Retrofit 2.9.0 + Gson     |
| Local Database    | Room 2.7.1                |
| Lifecycle & MVVM  | AndroidX Lifecycle 2.9.1  |
| Coroutines        | kotlinx.coroutines.android |
| Testing           | JUnit, Mockito, MockK     |

## Screenshot

<table>
  <tr>
    <td><img src="https://github.com/user-attachments/assets/3616a8ec-348c-499c-b51f-fefac192916c" alt="Screenshot 1" width="300"/></td>
    <td><img src="https://github.com/user-attachments/assets/d0aebee2-16c6-4026-b845-1e2fd9f3d846" alt="Screenshot 2" width="300"/></td>
    <td><img src="https://github.com/user-attachments/assets/c06bb842-7f4c-4f89-b092-c8b929a77918" alt="Screenshot 3" width="300"/></td>
  </tr>
</table>



