# DevTrack Kubernetes Performance Benchmarking

## Overview

Performance benchmarking of the DevTrack Spring Boot backend deployed on a local Kubernetes cluster using kind and k6.

The objective was to evaluate backend performance under concurrent load and compare the impact of running one versus two backend replicas.

## Technology Stack

- Kubernetes (kind)
- Docker
- k6
- Spring Boot
- PostgreSQL
- Python
- Matplotlib and Pandas

## Test Configuration

- Virtual users: 50
- Ramp-up duration: 20 seconds
- Steady-state duration: 60 seconds
- Ramp-down duration: 10 seconds
- Total test duration: 90 seconds
- Workload: 70% issue-list requests, 20% issue-search requests, 10% issue-creation requests.

## Results

| Metric | 1 Replica | 2 Replicas |
|---|---:|---:|
| Average latency | 15.50 ms | 13.19 ms |
| Median latency | 4.43 ms | 5.74 ms |
| P90 latency | 12.57 ms | 16.69 ms |
| P95 latency | 21.19 ms | 26.11 ms |
| Throughput | 192.69 req/s | 194.62 req/s |
| Total requests | 17,375 | 17,548 |
| Failure rate | 0% | 0% |

## Analysis

Both configurations completed the benchmark with zero failed HTTP requests and passed the configured thresholds:

- P95 latency below 500 ms.
- HTTP failure rate below 1%.

Two replicas achieved slightly higher throughput and lower average latency. However, one replica had lower median and P95 latency.

The results indicate that adding a second replica did not produce a significant performance improvement under this particular workload.

## Limitations

- Each configuration was tested once.
- Results may vary due to local machine resources and background activity.
- The workload may not have been intensive enough to demonstrate the full benefit of horizontal scaling.
- These measurements represent a local kind cluster, not a production Kubernetes environment.

## Reproducibility

The load test can be executed inside the Kubernetes cluster using:

```bash
k6 run /tmp/loadtest.js
```

The benchmark script and generated charts are stored in this directory.

## Generated Results

- `results/replica-comparison.csv`
- `results/average_latency.png`
- `results/p95_latency.png`
- `results/throughput.png`
- `generate_charts.py`
- `loadtest.js`





## Additional Benchmark Run

After moving benchmark credentials to environment variables, an additional test was performed using the same 50-VU workload.

| Metric | Result |
|---|---:|
| Average latency | 19.23 ms |
| Median latency | 5.95 ms |
| P90 latency | 17.24 ms |
| P95 latency | 29.90 ms |
| Throughput | 186.02 req/s |
| Total requests | 17,065 |
| HTTP failure rate | 0% |

Both configured thresholds passed:

- P95 latency below 500 ms.
- HTTP failure rate below 1%.

**Note:** This was an additional run, not a directly controlled replica comparison. Its results are reported separately from the initial one-replica versus two-replica experiment.





## Repeated Benchmark Comparison

To improve measurement reliability, three benchmark runs were performed for each Kubernetes deployment configuration using the same k6 workload.

### Test Configuration

- Virtual users: 50
- Test duration: 90 seconds per run
- Runs per configuration: 3
- Workload: 70% issue listing, 20% issue searching, 10% issue creation
- Environment: Local Kubernetes (kind)
- Error threshold: Less than 1%
- P95 latency threshold: Below 500 ms

### Results

| Metric | 1 Replica | 2 Replicas |
|---|---:|---:|
| Average throughput (req/s) | 190.68 | 189.14 |
| Average latency (ms) | 17.60 | 18.83 |
| Average P50 latency (ms) | 7.53 | 10.59 |
| Median P95 latency (ms) | 27.13 | 39.71 |
| HTTP error rate | 0% | 0% |
| Number of runs | 3 | 3 |

### Analysis

Both configurations passed the configured performance thresholds with zero HTTP failures.

Under the tested workload, increasing backend replicas from one to two did not improve throughput or latency. The two-replica configuration showed slightly lower throughput and higher median P95 latency.

This suggests that adding replicas alone did not improve performance under the tested conditions. Further investigation into database capacity, resource utilization, and request distribution would be needed to identify the bottleneck.

Results represent measurements from a local kind Kubernetes cluster and should not be interpreted as production-scale performance guarantees.

### Reproducibility

Individual k6 JSON summary exports for all six runs are stored in `benchmarks/results/`.