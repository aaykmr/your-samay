import ActivityKit
import WidgetKit
import SwiftUI

struct TimerLiveActivity: Widget {
    var body: some WidgetConfiguration {
        ActivityConfiguration(for: TimerActivityAttributes.self) { context in
            TimerLiveActivityView(state: context.state)
                .activityBackgroundTint(Color.black.opacity(0.8))
        } dynamicIsland: { context in
            DynamicIsland {
                DynamicIslandExpandedRegion(.leading) {
                    CircularTimerView(progress: context.state.progress)
                        .frame(width: 44, height: 44)
                }
                DynamicIslandExpandedRegion(.center) {
                    VStack(alignment: .leading) {
                        Text(context.state.appName).font(.headline)
                        Text(formatDuration(context.state.remainingSeconds))
                            .font(.title2.monospacedDigit())
                    }
                }
                DynamicIslandExpandedRegion(.trailing) {
                    Text("left").font(.caption)
                }
            } compactLeading: {
                CircularTimerView(progress: context.state.progress)
                    .frame(width: 20, height: 20)
            } compactTrailing: {
                Text(formatDuration(context.state.remainingSeconds))
                    .font(.caption2.monospacedDigit())
            } minimal: {
                CircularTimerView(progress: context.state.progress)
                    .frame(width: 18, height: 18)
            }
        }
    }
}

struct TimerLiveActivityView: View {
    let state: TimerActivityAttributes.ContentState

    var body: some View {
        HStack(spacing: 16) {
            CircularTimerView(progress: state.progress)
                .frame(width: 48, height: 48)
            VStack(alignment: .leading) {
                Text(state.appName).font(.headline)
                Text("\(formatDuration(state.remainingSeconds)) remaining")
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
            }
            Spacer()
        }
        .padding()
    }
}

struct CircularTimerView: View {
    let progress: Double

    var body: some View {
        ZStack {
            Circle()
                .stroke(Color.white.opacity(0.2), lineWidth: 4)
            Circle()
                .trim(from: 0, to: progress)
                .stroke(Color.purple, style: StrokeStyle(lineWidth: 4, lineCap: .round))
                .rotationEffect(.degrees(-90))
        }
    }
}

@main
struct LiveActivityBundle: WidgetBundle {
    var body: some Widget {
        TimerLiveActivity()
    }
}
