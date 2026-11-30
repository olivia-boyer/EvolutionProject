import csv
import glob

def average_runs(pattern):
    files = sorted(glob.glob(pattern))
    gen_best = {}
    gen_mean = {}

    for fname in files:
        with open(fname, "r") as f:
            reader = csv.DictReader(f)
            for row in reader:
                g = int(row["generation"])
                gen_best.setdefault(g, []).append(float(row["bestFitness"]))
                gen_mean.setdefault(g, []).append(float(row["meanFitness"]))

    avg_best = {g: sum(vals) / len(vals) for g, vals in gen_best.items()}
    avg_mean = {g: sum(vals) / len(vals) for g, vals in gen_mean.items()}
    return avg_best, avg_mean

r_best, r_mean = average_runs("default_s*.csv")
k_best, k_mean = average_runs("rank_s*.csv")

max_gen = max(max(r_best.keys()), max(k_best.keys()))

with open("combined_plot_data.csv", "w", newline="") as out:
    writer = csv.writer(out)
    writer.writerow(["Generation", "Roulette_Best", "Roulette_Mean", "Rank_Best", "Rank_Mean"])
    for g in range(max_gen + 1):
        writer.writerow([
            g,
            round(r_best[g], 2) if g in r_best else "",
            round(r_mean[g], 2) if g in r_mean else "",
            round(k_best[g], 2) if g in k_best else "",
            round(k_mean[g], 2) if g in k_mean else "",
        ])

print("Saved combined_plot_data.csv!")

