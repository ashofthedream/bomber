package ashes.of.bomber.snapshots;

public record TestCaseWorkerSnapshot(String worker, long currentIterationsCount, long errorsCount,
                                     long expectedRecordsCount, long caughtRecordsCount) {
}
