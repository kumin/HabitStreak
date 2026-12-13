import SwiftUI
import SwiftData

struct ContentView: View {
    @Environment(\.modelContext) private var modelContext
    @Query(sort: \Habit.createdAt) private var habits: [Habit]
    @State private var showingAdd = false

    var body: some View {
        NavigationStack {
            Group {
                if habits.isEmpty {
                    ContentUnavailableView {
                        Label("No habits yet", systemImage: "flame")
                    } description: {
                        Text("Add a habit and tick it off each day to build a streak.")
                    } actions: {
                        Button("Add a habit") { showingAdd = true }
                            .buttonStyle(.borderedProminent)
                    }
                } else {
                    List {
                        Section {
                            ForEach(habits) { habit in
                                HabitRow(habit: habit)
                            }
                            .onDelete(perform: delete)
                        } header: {
                            Text(progressText)
                        }
                    }
                }
            }
            .navigationTitle("Today")
            .toolbar {
                ToolbarItem(placement: .primaryAction) {
                    Button {
                        showingAdd = true
                    } label: {
                        Label("Add habit", systemImage: "plus")
                    }
                }
            }
            .sheet(isPresented: $showingAdd) {
                AddHabitView()
            }
        }
    }

    private var progressText: String {
        let done = habits.filter { $0.isDone(on: .now) }.count
        return "\(done) of \(habits.count) done today"
    }

    private func delete(at offsets: IndexSet) {
        for index in offsets {
            modelContext.delete(habits[index])
        }
    }
}

struct HabitRow: View {
    let habit: Habit

    var body: some View {
        let doneToday = habit.isDone(on: .now)
        let streak = habit.currentStreak()

        HStack(spacing: 12) {
            Text(habit.emoji)
                .font(.largeTitle)

            VStack(alignment: .leading, spacing: 4) {
                Text(habit.name)
                    .font(.headline)
                Text(streak == 0 ? "No streak yet" : "🔥 \(streak) day\(streak == 1 ? "" : "s") · best \(habit.bestStreak())")
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
                WeekDots(habit: habit)
            }

            Spacer()

            Button {
                withAnimation(.snappy) { habit.toggle() }
            } label: {
                Image(systemName: doneToday ? "checkmark.circle.fill" : "circle")
                    .font(.system(size: 34))
                    .foregroundStyle(doneToday ? Color.green : Color.secondary)
                    .contentTransition(.symbolEffect(.replace))
            }
            .buttonStyle(.plain)
            .accessibilityLabel(doneToday ? "Mark \(habit.name) not done" : "Mark \(habit.name) done")
            .sensoryFeedback(.success, trigger: doneToday) { _, isDone in isDone }
        }
        .padding(.vertical, 4)
    }
}

/// The last seven days, oldest on the left, today on the right.
struct WeekDots: View {
    let habit: Habit

    var body: some View {
        let calendar = Calendar.current
        let today = calendar.startOfDay(for: .now)
        let days = (0..<7).reversed().compactMap { calendar.date(byAdding: .day, value: -$0, to: today) }

        HStack(spacing: 6) {
            ForEach(days, id: \.self) { day in
                VStack(spacing: 2) {
                    Circle()
                        .fill(habit.isDone(on: day) ? Color.green : Color.secondary.opacity(0.25))
                        .frame(width: 12, height: 12)
                    Text(day.formatted(.dateTime.weekday(.narrow)))
                        .font(.system(size: 9))
                        .foregroundStyle(calendar.isDateInToday(day) ? .primary : .secondary)
                }
            }
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("\(days.filter { habit.isDone(on: $0) }.count) of the last 7 days done")
    }
}

#Preview {
    ContentView()
        .modelContainer(for: Habit.self, inMemory: true)
}
