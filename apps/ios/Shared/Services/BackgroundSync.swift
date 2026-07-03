import BackgroundTasks

enum BackgroundSync {
    static let taskIdentifier = "com.yoursamay.app.sync"

    static func register() {
        BGTaskScheduler.shared.register(forTaskWithIdentifier: taskIdentifier, using: nil) { task in
            guard let refreshTask = task as? BGAppRefreshTask else { return }
            handleSync(task: refreshTask)
        }
    }

    static func schedule() {
        let request = BGAppRefreshTaskRequest(identifier: taskIdentifier)
        request.earliestBeginDate = Date(timeIntervalSinceNow: 15 * 60)
        try? BGTaskScheduler.shared.submit(request)
    }

    private static func handleSync(task: BGAppRefreshTask) {
        schedule()
        task.expirationHandler = {}
        task.setTaskCompleted(success: true)
    }
}
