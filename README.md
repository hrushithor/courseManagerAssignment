MVVM Pattern

View (Fragment)
Handles UI and user interaction.

ViewModel
Holds UI state and interacts with UseCases.

Model (Repository + Room + API)
Manages local and remote data sources.

Room Database
Persistent local storage
Uses Flow for real-time updates
Supports insert, update, delete, and query operations

Hilt Dependency Injection

Ensures single database instance
Provides DAOs, repositories, and use cases
Reduces boilerplate
