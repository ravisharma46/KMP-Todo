import SwiftUI

struct ContentView: View {
    var body: some View {
        NavigationView {
            TodoListView()
        }
        .navigationViewStyle(.stack)
    }
}
