import SwiftUI

struct DailyLimitEditorView: View {
    @Binding var minutes: Int

    @State private var customText = ""

    private let presets = [15, 30, 45, 60, 90, 120, 180, 240]

    var body: some View {
        Section {
            LazyVGrid(columns: [GridItem(.adaptive(minimum: 76), spacing: 8)], spacing: 8) {
                ForEach(presets, id: \.self) { preset in
                    Button {
                        setMinutes(preset)
                    } label: {
                        Text(formatPreset(preset))
                            .font(.subheadline.weight(.medium))
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 10)
                            .background(minutes == preset ? Color.accentColor.opacity(0.2) : Color(.systemGray6))
                            .foregroundStyle(minutes == preset ? Color.accentColor : .primary)
                            .clipShape(RoundedRectangle(cornerRadius: 10))
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(.vertical, 4)
        } header: {
            Text("Quick picks")
        }

        Section {
            HStack {
                Text("Minutes")
                Spacer()
                TextField("e.g. 45", text: $customText)
                    .keyboardType(.numberPad)
                    .multilineTextAlignment(.trailing)
                    .frame(maxWidth: 100)
                    .onChange(of: customText) { _, newValue in
                        applyCustomText(newValue)
                    }
            }

            Stepper(value: $minutes, in: 1...480, step: 5) {
                Text("Adjust: \(formatDuration(minutes))")
            }

            Text("Daily limit: \(formatDuration(minutes))")
                .font(.caption)
                .foregroundStyle(.secondary)
        } header: {
            Text("Custom")
        } footer: {
            Text("Enter any value from 1 to 480 minutes (8 hours). Stepper changes by 5 minutes.")
        }
        .onAppear {
            customText = "\(minutes)"
        }
        .onChange(of: minutes) { _, newValue in
            if customText != "\(newValue)" {
                customText = "\(newValue)"
            }
        }
    }

    private func setMinutes(_ value: Int) {
        minutes = min(480, max(1, value))
        customText = "\(minutes)"
    }

    private func applyCustomText(_ text: String) {
        let digits = text.filter(\.isNumber)
        guard !digits.isEmpty, let value = Int(digits) else { return }
        minutes = min(480, max(1, value))
    }

    private func formatPreset(_ minutes: Int) -> String {
        if minutes >= 60, minutes % 60 == 0 {
            return "\(minutes / 60)h"
        }
        if minutes >= 60 {
            return "\(minutes / 60)h \(minutes % 60)m"
        }
        return "\(minutes)m"
    }

    private func formatDuration(_ minutes: Int) -> String {
        if minutes >= 60 {
            let h = minutes / 60
            let m = minutes % 60
            return m == 0 ? "\(h) hr" : "\(h) hr \(m) min"
        }
        return "\(minutes) min"
    }
}
