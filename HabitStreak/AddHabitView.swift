import SwiftUI
import SwiftData

struct AddHabitView: View {
    @Environment(\.modelContext) private var modelContext
    @Environment(\.dismiss) private var dismiss

    @State private var name = ""
    @State private var emoji = "✅"

    private let emojis = ["✅", "💧", "🏃", "📚", "🧘", "🥗", "😴", "🦷", "💪", "✍️", "🎸", "🌱", "🚶", "💊", "🧹", "📵"]

    private var trimmedName: String {
        name.trimmingCharacters(in: .whitespacesAndNewlines)
    }

    var body: some View {
        NavigationStack {
            Form {
                Section("Habit") {
                    TextField("e.g. Drink 8 glasses of water", text: $name)
                        .onSubmit(save)
                }

                Section("Icon") {
                    LazyVGrid(columns: Array(repeating: GridItem(.flexible()), count: 8), spacing: 12) {
                        ForEach(emojis, id: \.self) { option in
                            Text(option)
                                .font(.title2)
                                .frame(width: 36, height: 36)
                                .background(
                                    Circle().fill(option == emoji ? Color.accentColor.opacity(0.25) : .clear)
                                )
                                .onTapGesture { emoji = option }
                                .accessibilityAddTraits(option == emoji ? [.isButton, .isSelected] : .isButton)
                        }
                    }
                    .padding(.vertical, 4)
                }
            }
            .navigationTitle("New habit")
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Add", action: save)
                        .disabled(trimmedName.isEmpty)
                }
            }
        }
    }

    private func save() {
        guard !trimmedName.isEmpty else { return }
        modelContext.insert(Habit(name: trimmedName, emoji: emoji))
        dismiss()
    }
}
