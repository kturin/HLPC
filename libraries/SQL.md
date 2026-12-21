# HLPC SQL Library

*HLPC v0.2.2 · Draft · Candidate database operations and protocols*

These [ordinary extensions](README.md) describe what callers can learn from a database operation. The sketches leave the SQL dialect and driver open. The write examples assume an explicit transaction.

## Reading rows

A query can succeed with zero rows. The result set describes the rows returned by that successful read.

```hlpc
DEFINE Query
    READ execute(statement, parameters)
        RETURNS success(result-set), failure(reason)
        GUARANTEE a successful read with no matches returns an empty result set
        FORBID reporting a failed read as an empty result set

DEFINE ResultSet
    CONST columns
    CONST rows
    INVARIANT each row has a value for every result column, possibly null
    NOT GUARANTEED a stable row order without an explicit ordering
```

## Changing rows

These drafts report the effect of one successful statement on its target table. A later rollback can still undo the change.

```hlpc
DEFINE Insert
    ACTION execute(table, rows)
        RETURNS inserted(count), failure(reason)
        GUARANTEE on success count is the number of rows added to table

DEFINE Update
    ACTION execute(table, condition, changes)
        RETURNS updated(count), failure(reason)
        GUARANTEE only rows matching condition are eligible for changes
        UNRESOLVED whether count includes matches whose values stayed the same

DEFINE Delete
    ACTION execute(table, condition)
        RETURNS deleted(count), failure(reason)
        GUARANTEE on success count is the number of matching rows removed from table
        UNSPECIFIED effects of cascading deletes on other tables
```

## Transaction

This sketch groups writes into one commit. The [extension guide](../EXTENSION-GUIDE.md#3-persistence-repeatability-and-transactions) illustrates `DurableTransaction`, a different contract covering durable changes, conflict handling and restart durability.

```hlpc
DEFINE Transaction
    CONST transaction-id
    GUARANTEE all enclosed database changes commit together OR none commit
    GUARANTEE rollback discards the transaction's uncommitted changes
    UNRESOLVED which intermediate changes other transactions can observe
```

## Commit and recovery

Suppose the connection drops after the database commits but before the acknowledgement arrives. The caller needs evidence about that particular transaction before repeating its writes. These sketches assume the caller retains a unique transaction identity across reconnects. The project must explain how it can obtain evidence for that identity. The driver may offer no such lookup.

```hlpc
DEFINE Commit
    ACTION request(transaction-id)
        RETURNS committed, rolled-back, unknown
        GUARANTEE loss of acknowledgement alone leaves the outcome unknown

DEFINE RecoverCommit
    READ resolve(transaction-id)
        RETURNS committed, rolled-back, unknown
        FORBID reporting a final outcome without evidence for this transaction-id
        GUARANTEE missing evidence leaves the outcome unknown
        UNRESOLVED how the database retains and exposes the decision
```
