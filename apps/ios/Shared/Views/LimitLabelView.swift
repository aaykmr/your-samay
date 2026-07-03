import FamilyControls
import ManagedSettings
import SwiftUI

/// Renders the real app/category/website name from Family Controls tokens when possible.
struct LimitLabelView: View {
    let platformAppToken: String
    let fallbackName: String
    let selection: FamilyActivitySelection

    init(
        platformAppToken: String,
        fallbackName: String,
        selection: FamilyActivitySelection = SelectionStorage.load()
    ) {
        self.platformAppToken = platformAppToken
        self.fallbackName = fallbackName
        self.selection = selection
    }

    var body: some View {
        Group {
            if let token = SelectionTokenKey.applicationToken(for: platformAppToken, in: selection) {
                Label(token)
            } else if let token = SelectionTokenKey.categoryToken(for: platformAppToken, in: selection) {
                Label(token)
            } else if let token = SelectionTokenKey.webDomainToken(for: platformAppToken, in: selection) {
                Label(token)
            } else {
                Text(fallbackName)
            }
        }
    }
}
