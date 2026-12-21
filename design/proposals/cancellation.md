# What can an observer rely on after cancellation?

**Open proposal for the [greenhouse example](../../examples/greenhouse.hlpc).**
Keep the alarm and water accounting guarantees local to this module. A sensor alarm survives cancellation
of the run that detected the fault. When an observer sees the run finish,
the daily total already includes the water delivered by that run.

[The draft on cancellation](../../SPECIFICATION.md#63-completion-cancellation-and-cleanup)
invalidates ordinary future work and leaves cleanup rights open. The
greenhouse makes a useful test because a single run can cancel itself,
leave an irreversible effect and owe an update to shared state.

The example keeps its completion monitor active from acceptance. [D21](../DESIGN-STATUS.md#d21--waiting-for-identified-work) lets a late waiter learn that a run was cancelled. A late check of the daily total cannot establish what the monitor saw at completion. The timing of cleanup remains the question here.

## Follow one run

Suppose the tomato row has received 3 litres today. Run R delivers another
2 litres before its sensor becomes unavailable. Assume no other deliveries,
no change of day and no further flow while the valve closes.

| Step | What happens | What to check |
|---|---|---|
| 1 | R calls `raise-sensor-fault` synchronously. | The helper raises the zone fault. |
| 2 | The helper cancels unfinished irrigation for this zone. | R itself matches. Can the helper still reach `START alarm(sensor-fault)`? |
| 3 | R's `FINALLY` closes the valve and begins accounting for delivery. | The measured 2 litres belong to R. |
| 4 | During accounting, `emergency-response` cancels all unfinished irrigation. | Can a second cancellation interrupt or repeat the update? |
| 5 | The monitor checks R at `FINISHES WITH cancelled`. | Under the proposal, the total is already 5 litres and the valve has closed. |

Steps 3 to 5 show the proposed order. The existing requirement to close
and record before pump reuse allows a gap if the pump stays idle. For
example, a handler could observe 3 litres at completion and 5 litres by
the next scan. The example's `water-accountability` monitor already expects
the entry at completion. A test that checks only the next scan misses this.

## Who starts the alarm?

The scan and R use the same helper. When the scan calls it, cancelling
irrigation leaves the scan outside the target. When R calls it, one reader
may stop the entire call chain immediately. Another may let the helper
finish before suppressing R's continuation. In the first reading the
sensor alarm can disappear. The handler for `failure` cannot rescue a
`cancelled` run and would signal a different fault anyway.

Give the controller responsibility for the alarm as soon as the zone
enters the faulted state. For example, replace the helper's alarm start
with an independent handler for each zone, leaving the cancellation in
the helper. This sketch assumes the controller observes every transition.

```hlpc
FOR EACH zone in growing-zones
    WHEN zone.fault CHANGES TO raised
        START alarm(sensor-fault)
```

This would request one alarm per fault episode. If every bad reading
needs its own alarm, let the controller handle each fault report instead.
Moving the start above `CANCEL` alone still leaves the lifetime of the
started work open. Neither approach guarantees delivery by an external
alarm service.

## What may cleanup write?

Permit R to close its own valve and account for its measured delivery
exactly once. An ordinary operation that records delivery by run identity
can ignore duplicate reports. R has no reason to clear a newer fault or
overwrite the total with a snapshot taken when it started. The example
separately assumes a metered cutoff at the daily limit. Recording water
after delivery cannot enforce that limit by itself.

These contracts express the proposed obligations locally.

```hlpc
GUARANTEE each transition into a sensor fault triggers an alarm request
    even if the run that detected it is cancelled
GUARANTEE by the time an irrigation run FINISHES
    its valve is closed and its delivered volume counts exactly once in the daily total
```

If accounting stalls, this choice can delay completion indefinitely. An
alternative lets observers see cancellation immediately and tracks
accounting separately. It would require changing the monitor to check
the later record and retaining the existing restriction on pump reuse.

Should the greenhouse wait for accounting even when recording fails?
Should a second cancellation be able to interrupt cleanup? The example
can settle those questions locally without deciding when every HLPC
invocation finishes.
