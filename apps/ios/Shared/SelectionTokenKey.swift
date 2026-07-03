import FamilyControls
import Foundation
import ManagedSettings

enum SelectionTokenKey {
    static func app(_ token: ApplicationToken) -> String {
        "app:\(token.hashValue)"
    }

    static func category(_ token: ActivityCategoryToken) -> String {
        "cat:\(token.hashValue)"
    }

    static func web(_ token: WebDomainToken) -> String {
        "web:\(token.hashValue)"
    }

    static func applicationToken(for key: String, in selection: FamilyActivitySelection) -> ApplicationToken? {
        guard key.hasPrefix("app:") else { return nil }
        return selection.applicationTokens.first { app($0) == key }
    }

    static func categoryToken(for key: String, in selection: FamilyActivitySelection) -> ActivityCategoryToken? {
        guard key.hasPrefix("cat:") else { return nil }
        return selection.categoryTokens.first { category($0) == key }
    }

    static func webDomainToken(for key: String, in selection: FamilyActivitySelection) -> WebDomainToken? {
        guard key.hasPrefix("web:") else { return nil }
        return selection.webDomainTokens.first { web($0) == key }
    }
}

extension FamilyActivitySelection {
    var isEmpty: Bool {
        applicationTokens.isEmpty && categoryTokens.isEmpty && webDomainTokens.isEmpty
    }

    var totalCount: Int {
        applicationTokens.count + categoryTokens.count + webDomainTokens.count
    }
}
