import Foundation
import SwiftData

@Model
final class Habit {
    var name: String
    var emoji: String
    var createdAt: Date
    /// One entry per completed day, stored as the start of that day.
    var completions: [Date]

    init(name: String, emoji: String = "✅", createdAt: Date = .now) {
        self.name = name
        self.emoji = emoji
        self.createdAt = createdAt
        self.completions = []
    }

    func isDone(on day: Date, calendar: Calendar = .current) -> Bool {
        completions.contains { calendar.isDate($0, inSameDayAs: day) }
    }

    /// Marks the day done, or undoes it if it was already done.
    func toggle(on day: Date = .now, calendar: Calendar = .current) {
        if let index = completions.firstIndex(where: { calendar.isDate($0, inSameDayAs: day) }) {
            completions.remove(at: index)
        } else {
            completions.append(calendar.startOfDay(for: day))
        }
    }

    /// Consecutive days done, ending today. If today isn't done yet the streak
    /// is still alive, so it counts back from yesterday.
    func currentStreak(asOf today: Date = .now, calendar: Calendar = .current) -> Int {
        let days = Set(completions.map { calendar.startOfDay(for: $0) })
        var day = calendar.startOfDay(for: today)
        if !days.contains(day) {
            guard let yesterday = calendar.date(byAdding: .day, value: -1, to: day) else { return 0 }
            day = yesterday
        }
        var count = 0
        while days.contains(day) {
            count += 1
            guard let previous = calendar.date(byAdding: .day, value: -1, to: day) else { break }
            day = previous
        }
        return count
    }

    /// Longest run of consecutive days ever done.
    func bestStreak(calendar: Calendar = .current) -> Int {
        let days = Set(completions.map { calendar.startOfDay(for: $0) }).sorted()
        var best = 0
        var run = 0
        var previous: Date?
        for day in days {
            if let previous,
               let next = calendar.date(byAdding: .day, value: 1, to: previous),
               calendar.isDate(next, inSameDayAs: day) {
                run += 1
            } else {
                run = 1
            }
            best = max(best, run)
            previous = day
        }
        return best
    }
}
