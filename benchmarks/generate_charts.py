import pandas as pd
import matplotlib.pyplot as plt
from pathlib import Path

results_dir = Path("benchmarks/results")
df = pd.read_csv(results_dir / "replica-comparison.csv")

charts = [
    ("AvgLatency_ms", "Average Response Time (ms)", "average_latency.png"),
    ("P95_ms", "95th Percentile Latency (ms)", "p95_latency.png"),
    ("Throughput_req_sec", "Throughput (requests/second)", "throughput.png"),
]

for column, title, filename in charts:
    plt.figure(figsize=(8, 5))
    plt.bar(df["Configuration"], df[column])
    plt.title(title)
    plt.ylabel(title)
    plt.xlabel("Kubernetes Configuration")
    plt.tight_layout()
    plt.savefig(results_dir / filename, dpi=150)
    plt.close()

print("Charts generated successfully!")