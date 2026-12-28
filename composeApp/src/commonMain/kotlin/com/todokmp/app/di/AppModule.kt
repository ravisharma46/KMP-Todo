package com.todokmp.app.di

import com.todokmp.app.data.local.TodoDao
import com.todokmp.app.data.local.TodoDatabase
import com.todokmp.app.data.local.TodoDatabaseFactory
import com.todokmp.app.data.repository.OfflineTodoRepository
import com.todokmp.app.domain.repository.TodoRepository
import com.todokmp.app.domain.usecase.AddTodoUseCase
import com.todokmp.app.domain.usecase.DeleteCompletedTodosUseCase
import com.todokmp.app.domain.usecase.DeleteTodoUseCase
import com.todokmp.app.domain.usecase.ObserveTodosUseCase
import com.todokmp.app.domain.usecase.ToggleTodoUseCase
import com.todokmp.app.presentation.todo.TodoViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

fun appModule(databaseFactory: TodoDatabaseFactory) = module {
    single<TodoDatabase> { databaseFactory.create() }
    single<TodoDao> { get<TodoDatabase>().todoDao() }

    single<TodoRepository> { OfflineTodoRepository(get()) }

    factory { ObserveTodosUseCase(get()) }
    factory { AddTodoUseCase(get()) }
    factory { ToggleTodoUseCase(get()) }
    factory { DeleteTodoUseCase(get()) }
    factory { DeleteCompletedTodosUseCase(get()) }

    viewModel { TodoViewModel(get(), get(), get(), get(), get()) }
}
