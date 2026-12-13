import SwiftUI
import SwiftData

@main
struct HabitStreakApp: App {
    var body: some Scene {
        WindowGroup {
            ContentView()
        }
        .modelContainer(for: Habit.self)
    }
}
