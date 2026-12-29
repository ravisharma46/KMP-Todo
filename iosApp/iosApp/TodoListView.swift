import SwiftUI
import ComposeApp

final class ObservableTodoViewModel: ObservableObject {
    private let viewModel: TodoViewModel
    private var cancellable: FlowCancellable?

    @Published var state: TodoUiState

    init(viewModel: TodoViewModel = KoinHelper.shared.getTodoViewModel()) {
        self.viewModel = viewModel
        self.state = (viewModel.uiState.value as? TodoUiState) ?? TodoUiState(
            todos: [],
            isAddDialogOpen: false,
            newTitle: "",
            newDescription: "",
            showTitleError: false
        )
        self.cancellable = KoinHelper.shared.observeTodoState(viewModel: viewModel) { [weak self] newState in
            self?.state = newState
        }
    }

    deinit {
        cancellable?.cancel()
    }

    func openAddDialog() { viewModel.openAddDialog() }
    func dismissAddDialog() { viewModel.dismissAddDialog() }
    func onTitleChange(_ title: String) { viewModel.onTitleChange(title: title) }
    func onDescriptionChange(_ description: String) { viewModel.onDescriptionChange(description: description) }
    func submitNewTodo() { viewModel.submitNewTodo() }
    func toggleTodo(_ item: TodoItem) { viewModel.toggleTodo(item: item) }
    func deleteTodo(id: Int64) { viewModel.deleteTodo(id: id) }
    func clearCompleted() { viewModel.clearCompleted() }
}

struct TodoListView: View {
    @StateObject private var vm = ObservableTodoViewModel()

    var body: some View {
        Group {
            if vm.state.todos.isEmpty {
                VStack(spacing: 12) {
                    Image(systemName: "checkmark.circle")
                        .font(.system(size: 56))
                        .foregroundColor(.accentColor.opacity(0.75))
                    Text("No tasks yet")
                        .font(.headline)
                    Text("Tap + to add a todo task. Everything works offline.")
                        .font(.subheadline)
                        .foregroundColor(.secondary)
                        .multilineTextAlignment(.center)
                        .padding(.horizontal, 32)
                }
                .frame(maxWidth: .infinity, maxHeight: .infinity)
            } else {
                List {
                    ForEach(vm.state.todos, id: \.id) { todo in
                        TodoRowView(
                            item: todo,
                            onToggle: { vm.toggleTodo(todo) },
                            onDelete: { vm.deleteTodo(id: todo.id) }
                        )
                    }
                    .onDelete { indexSet in
                        for index in indexSet {
                            let todo = vm.state.todos[index]
                            vm.deleteTodo(id: todo.id)
                        }
                    }
                }
                .listStyle(.insetGrouped)
            }
        }
        .navigationTitle("Offline Todos")
        .toolbar {
            ToolbarItem(placement: .navigationBarLeading) {
                NavigationLink(destination: WeatherView()) {
                    Label("Weather", systemImage: "cloud.sun.fill")
                }
            }
            ToolbarItemGroup(placement: .navigationBarTrailing) {
                if vm.state.completedCount > 0 {
                    Button("Clear (\(vm.state.completedCount))") {
                        vm.clearCompleted()
                    }
                }
                Button(action: vm.openAddDialog) {
                    Image(systemName: "plus")
                }
                .accessibilityLabel("Add todo task")
            }
        }
        .sheet(isPresented: Binding(
            get: { vm.state.isAddDialogOpen },
            set: { isPresented in
                if !isPresented { vm.dismissAddDialog() }
            }
        )) {
            AddTodoSheet(
                title: Binding(
                    get: { vm.state.newTitle },
                    set: { vm.onTitleChange($0) }
                ),
                description: Binding(
                    get: { vm.state.newDescription },
                    set: { vm.onDescriptionChange($0) }
                ),
                showTitleError: vm.state.showTitleError,
                onCancel: vm.dismissAddDialog,
                onAdd: vm.submitNewTodo
            )
        }
    }
}

private struct TodoRowView: View {
    let item: TodoItem
    let onToggle: () -> Void
    let onDelete: () -> Void

    var body: some View {
        HStack(spacing: 12) {
            Button(action: onToggle) {
                Image(systemName: item.isCompleted ? "checkmark.circle.fill" : "circle")
                    .font(.title3)
                    .foregroundColor(item.isCompleted ? .accentColor : .secondary)
            }
            .buttonStyle(.plain)

            VStack(alignment: .leading, spacing: 3) {
                Text(item.title)
                    .font(.body)
                    .strikethrough(item.isCompleted)
                    .foregroundColor(item.isCompleted ? .secondary : .primary)
                    .lineLimit(2)

                if !item.description_.isEmpty {
                    Text(item.description_)
                        .font(.caption)
                        .foregroundColor(.secondary)
                        .lineLimit(3)
                }
            }

            Spacer()

            Button(action: onDelete) {
                Image(systemName: "trash")
                    .foregroundColor(.red)
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Delete task")
        }
        .padding(.vertical, 4)
    }
}

private struct AddTodoSheet: View {
    @Binding var title: String
    @Binding var description: String
    let showTitleError: Bool
    let onCancel: () -> Void
    let onAdd: () -> Void

    var body: some View {
        NavigationView {
            Form {
                Section(header: Text("Task")) {
                    TextField("Task title (e.g., Buy groceries)", text: $title)
                    if showTitleError {
                        Text("Please enter a task title")
                            .font(.caption)
                            .foregroundColor(.red)
                    }
                    TextField("Notes (optional)", text: $description)
                }
            }
            .navigationTitle("New Todo Task")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel", action: onCancel)
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Add Task", action: onAdd)
                }
            }
        }
    }
}
