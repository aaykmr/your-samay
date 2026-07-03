import ActivityKit
import Foundation

@MainActor
final class LiveActivityManager {
    static let shared = LiveActivityManager()
    private var currentActivity: Activity<TimerActivityAttributes>?

    private init() {}

    func start(appName: String, remainingSeconds: Int, totalSeconds: Int) {
        guard ActivityAuthorizationInfo().areActivitiesEnabled else { return }
        end()

        let attributes = TimerActivityAttributes(appName: appName)
        let state = TimerActivityAttributes.ContentState(
            appName: appName,
            remainingSeconds: remainingSeconds,
            totalSeconds: totalSeconds,
            progress: totalSeconds > 0 ? Double(remainingSeconds) / Double(totalSeconds) : 0
        )

        do {
            currentActivity = try Activity.request(
                attributes: attributes,
                content: .init(state: state, staleDate: nil),
                pushType: nil
            )
        } catch {
            print("Live Activity start failed: \(error)")
        }
    }

    func update(appName: String, remainingSeconds: Int, totalSeconds: Int) {
        guard let activity = currentActivity else {
            start(appName: appName, remainingSeconds: remainingSeconds, totalSeconds: totalSeconds)
            return
        }
        let state = TimerActivityAttributes.ContentState(
            appName: appName,
            remainingSeconds: remainingSeconds,
            totalSeconds: totalSeconds,
            progress: totalSeconds > 0 ? Double(remainingSeconds) / Double(totalSeconds) : 0
        )
        Task {
            await activity.update(.init(state: state, staleDate: nil))
        }
    }

    func end() {
        guard let activity = currentActivity else { return }
        Task {
            await activity.end(nil, dismissalPolicy: .immediate)
        }
        currentActivity = nil
    }
}
