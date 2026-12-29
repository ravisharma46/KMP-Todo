import SwiftUI
import ComposeApp

final class ObservableWeatherViewModel: ObservableObject {
    private let viewModel: WeatherViewModel
    private var cancellable: FlowCancellable?

    @Published var state: WeatherUiState

    init(viewModel: WeatherViewModel = KoinHelper.shared.getWeatherViewModel()) {
        self.viewModel = viewModel
        self.state = (viewModel.uiState.value as? WeatherUiState) ?? WeatherUiState(
            isLoading: true,
            forecast: nil,
            errorMessage: nil
        )
        self.cancellable = KoinHelper.shared.observeWeatherState(viewModel: viewModel) { [weak self] newState in
            self?.state = newState
        }
    }

    deinit {
        cancellable?.cancel()
    }

    func refresh() {
        viewModel.loadForecast()
    }
}

struct WeatherView: View {
    @StateObject private var vm = ObservableWeatherViewModel()

    var body: some View {
        Group {
            if vm.state.isLoading {
                ProgressView("Loading forecast...")
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
            } else if let error = vm.state.errorMessage {
                VStack(spacing: 12) {
                    Text(error)
                        .foregroundColor(.red)
                        .multilineTextAlignment(.center)
                    Button("Retry", action: vm.refresh)
                        .buttonStyle(.borderedProminent)
                }
                .padding()
                .frame(maxWidth: .infinity, maxHeight: .infinity)
            } else if let forecast = vm.state.forecast {
                List {
                    if let current = forecast.currentWeather {
                        Section(header: Text("Current Weather · Berlin")) {
                            VStack(alignment: .leading, spacing: 6) {
                                Text("\(String(format: "%.1f", current.temperatureCelsius)) °C")
                                    .font(.largeTitle.bold())
                                Text("Wind: \(String(format: "%.1f", current.windSpeedKmh)) km/h · \(current.time) (\(forecast.timezone))")
                                    .font(.caption)
                                    .foregroundColor(.secondary)
                            }
                            .padding(.vertical, 6)
                        }
                    }

                    Section(header: Text("Hourly Forecast (\(forecast.hourly.count) hours)")) {
                        ForEach(forecast.hourly, id: \.time) { hour in
                            HStack {
                                VStack(alignment: .leading, spacing: 2) {
                                    Text(hour.time.replacingOccurrences(of: "T", with: " "))
                                        .font(.subheadline)
                                    Text("Humidity \(hour.humidityPercent)% · Wind \(String(format: "%.1f", hour.windSpeedKmh)) km/h")
                                        .font(.caption)
                                        .foregroundColor(.secondary)
                                }
                                Spacer()
                                Text("\(String(format: "%.1f", hour.temperatureCelsius)) °C")
                                    .font(.headline)
                                    .foregroundColor(.accentColor)
                            }
                            .padding(.vertical, 2)
                        }
                    }
                }
                .listStyle(.insetGrouped)
            }
        }
        .navigationTitle("Weather Forecast")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .navigationBarTrailing) {
                Button(action: vm.refresh) {
                    Image(systemName: "arrow.clockwise")
                }
            }
        }
    }
}
