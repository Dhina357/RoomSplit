import { useEffect, useState } from "react";
import { addExpense, createGroup, getBalances, getExpenses, joinGroup } from "./api.js";

const money = value => new Intl.NumberFormat("en-IN", {
  style: "currency", currency: "INR"
}).format(Number(value || 0));

export default function App() {
  const [group, setGroup] = useState(() => {
    try { return JSON.parse(localStorage.getItem("roomsplit-group")); }
    catch { return null; }
  });
  const [expenses, setExpenses] = useState([]);
  const [balances, setBalances] = useState([]);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const [mode, setMode] = useState("create");

  async function refresh() {
    if (!group?.groupId) return;
    try {
      const [expenseData, balanceData] = await Promise.all([
        getExpenses(group.groupId), getBalances(group.groupId)
      ]);
      setExpenses(expenseData);
      setBalances(balanceData);
    } catch (err) { setError(err.message); }
  }

  useEffect(() => { refresh(); }, [group?.groupId]);

  function saveGroup(data) {
    localStorage.setItem("roomsplit-group", JSON.stringify(data));
    setGroup(data);
    setError("");
  }

  async function handleGroupSubmit(event) {
    event.preventDefault();
    const formElement = event.currentTarget;
    const form = new FormData(formElement);
    setBusy(true);
    setError("");
    const payload = mode === "create"
      ? { groupName: form.get("groupName"), ownerName: form.get("name"), ownerEmail: form.get("email") }
      : { inviteCode: form.get("inviteCode"), name: form.get("name"), email: form.get("email") };
    try {
      const result = mode === "create" ? await createGroup(payload) : await joinGroup(payload);
      saveGroup(result);
      formElement.reset();
    } catch (err) { setError(err.message); }
    finally { setBusy(false); }
  }

  async function handleExpenseSubmit(event) {
    event.preventDefault();
    const formElement = event.currentTarget;
    const form = new FormData(formElement);
    setBusy(true);
    setError("");
    const splitType = form.get("splitType");
    const participantIds = splitType === "EQUAL"
      ? form.getAll("participantIds").map(Number) : [];
    const customShares = splitType === "CUSTOM"
      ? balances.filter(member => form.get(`custom-${member.memberId}`))
          .map(member => ({
            memberId: member.memberId,
            amount: Number(form.get(`custom-${member.memberId}`))
          })) : [];
    const payload = {
      paidByMemberId: Number(form.get("paidByMemberId")),
      description: form.get("description"),
      amount: Number(form.get("amount")),
      splitType,
      participantIds,
      customShares
    };
    try {
      await addExpense(group.groupId, payload);
      formElement.reset();
      await refresh();
    } catch (err) { setError(err.message); }
    finally { setBusy(false); }
  }

  if (!group) {
    return (
      <main className="page narrow">
        <header className="brand"><span className="brand-mark">R</span><div><h1>RoomSplit</h1><p>Shared expenses, made simple.</p></div></header>
        <section className="panel">
          <div className="tabs">
            <button type="button" className={mode === "create" ? "active" : ""} onClick={() => setMode("create")}>Create group</button>
            <button type="button" className={mode === "join" ? "active" : ""} onClick={() => setMode("join")}>Join group</button>
          </div>
          <form onSubmit={handleGroupSubmit} className="form">
            {mode === "create" && <label>Group name<input name="groupName" placeholder="Flat 302" required maxLength="100" /></label>}
            {mode === "join" && <label>Invite code<input name="inviteCode" placeholder="AB12CD34" required /></label>}
            <label>Your name<input name="name" placeholder="Your name" required maxLength="80" /></label>
            <label>Email<input name="email" type="email" placeholder="you@example.com" required /></label>
            <button className="primary" disabled={busy}>{busy ? "Please wait..." : mode === "create" ? "Create group" : "Join group"}</button>
          </form>
          {error && <p className="error">{error}</p>}
        </section>
      </main>
    );
  }

  return (
    <main className="page">
      <header className="topbar">
        <div className="brand"><span className="brand-mark">R</span><div><h1>RoomSplit</h1><p>{group.groupName}</p></div></div>
        <button type="button" className="secondary" onClick={() => {
          localStorage.removeItem("roomsplit-group"); setGroup(null);
          setExpenses([]); setBalances([]);
        }}>Switch group</button>
      </header>

      <section className="welcome">
        <div><p className="eyebrow">YOUR HOUSEHOLD</p><h2>{group.groupName}</h2><p>Share the invite code with your roommates.</p></div>
        <div className="invite"><span>INVITE CODE</span><strong>{group.inviteCode}</strong></div>
      </section>

      {error && <p className="error notice">{error}</p>}

      <section className="stats">
        <article className="stat"><span>Members</span><strong>{balances.length}</strong></article>
        <article className="stat"><span>Total expenses</span><strong>{expenses.length}</strong></article>
        <article className="stat"><span>Total spent</span><strong>{money(expenses.reduce((sum, item) => sum + Number(item.amount), 0))}</strong></article>
      </section>

      <div className="columns">
        <section className="panel">
          <div className="section-heading"><div><p className="eyebrow">TRANSACTIONS</p><h2>Add an expense</h2></div></div>
          <form onSubmit={handleExpenseSubmit} className="form">
            <label>Description<input name="description" placeholder="Groceries, electricity..." required maxLength="150" /></label>
            <label>Amount (₹)<input name="amount" type="number" min="0.01" step="0.01" placeholder="1200.00" required /></label>
            <label>Paid by<select name="paidByMemberId" required defaultValue=""><option value="" disabled>Select member</option>{balances.map(m => <option key={m.memberId} value={m.memberId}>{m.memberName}</option>)}</select></label>
            <label>Split type<select name="splitType" defaultValue="EQUAL"><option value="EQUAL">Split equally</option><option value="CUSTOM">Custom amounts</option></select></label>
            <p className="helper">For an equal split, select participants. For a custom split, enter each participant's share.</p>
            <div className="participant-list">
              {balances.map(m => <label className="participant" key={m.memberId}>
                <span>{m.memberName}</span><input name="participantIds" type="checkbox" value={m.memberId} />
              </label>)}
            </div>
            <div className="custom-shares">
              <p className="helper">Custom split amounts (fill only when using custom split)</p>
              {balances.map(m => <label key={m.memberId}>{m.memberName}
                <input name={`custom-${m.memberId}`} type="number" min="0.01" step="0.01" placeholder="0.00" />
              </label>)}
            </div>
            <button className="primary" disabled={busy || balances.length === 0}>{busy ? "Saving..." : "Save expense"}</button>
          </form>
        </section>

        <section className="panel">
          <div className="section-heading"><div><p className="eyebrow">OVERVIEW</p><h2>Member balances</h2></div><button type="button" className="text-button" onClick={refresh}>Refresh</button></div>
          {balances.length === 0 ? <p className="empty">No members found yet.</p> : balances.map(member => (
            <div className="balance-row" key={member.memberId}>
              <div><strong>{member.memberName}</strong><small>Paid {money(member.paid)} · Share {money(member.owed)}</small></div>
              <strong className={Number(member.netBalance) >= 0 ? "positive" : "negative"}>
                {Number(member.netBalance) > 0 ? "+" : ""}{money(member.netBalance)}
              </strong>
            </div>
          ))}
          <p className="helper">Positive means this member should receive money. Negative means this member owes money.</p>
        </section>
      </div>

      <section className="panel history">
        <div className="section-heading"><div><p className="eyebrow">RECENT ACTIVITY</p><h2>Expenses</h2></div></div>
        {expenses.length === 0 ? <p className="empty">No expenses recorded yet. Add the first one above.</p> : expenses.map(expense => (
          <article className="expense-row" key={expense.expenseId}>
            <div><strong>{expense.description}</strong>
              <small>Paid by {expense.paidByName} · {expense.splitType} split</small>
              <small>{expense.shares.map(s => `${s.memberName}: ${money(s.amount)}`).join(" · ")}</small>
            </div>
            <strong>{money(expense.amount)}</strong>
          </article>
        ))}
      </section>
      <footer>RoomSplit · Track shared expenses clearly.</footer>
    </main>
  );
}