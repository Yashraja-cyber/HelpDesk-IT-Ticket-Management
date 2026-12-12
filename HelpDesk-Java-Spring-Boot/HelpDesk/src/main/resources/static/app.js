'use strict';
const $ = id => document.getElementById(id);
let tickets = [], categories = [], overdueIds = new Set();
async function api(path, method = 'GET', body) {
  const response = await fetch('/api/' + path, {method, ...(body === undefined ? {} : {headers:{'Content-Type':'application/json'}, body:JSON.stringify(body)})});
  if (!response.ok) {
    const data = await response.json().catch(() => ({}));
    throw new Error(data.error || Object.values(data).join('; ') || `Request failed (${response.status})`);
  }
  return response.status === 204 ? null : response.json();
}
function cell(row, value, detail) {
  const td = row.insertCell(); td.textContent = value ?? '—';
  if (detail) {const small = document.createElement('small'); small.textContent = detail; td.append(small);}
  return td;
}
function button(label, action, kind = 'secondary') {
  const b = document.createElement('button'); b.textContent = label; b.className = kind; b.onclick = action; return b;
}
function render() {
  const term = $('search').value.toLowerCase(), filter = $('filter').value;
  const list = tickets.filter(t => (!filter || (filter === 'OVERDUE' ? overdueIds.has(t.id) : t.status === filter)) && [t.id,t.title,t.reporter,t.assignee,t.description,t.category?.name].join(' ').toLowerCase().includes(term));
  $('rows').replaceChildren();
  if (!list.length) {const r = $('rows').insertRow(); cell(r,'No matching tickets.').colSpan = 7; return;}
  for (const t of list) {
    const r = $('rows').insertRow();
    cell(r,`#${t.id} · ${t.title}`,t.description); cell(r,t.reporter,t.assignee ? `Assigned: ${t.assignee}` : 'Unassigned');
    cell(r,t.category?.name); cell(r,t.priority); cell(r,t.status.replaceAll('_',' '));
    const due = cell(r,t.dueDate?.replace('T',' ').slice(0,16)); if(overdueIds.has(t.id)) due.className='late';
    const a = cell(r,''); a.append(button('Edit',()=>edit(t)),button('Delete',async()=>{
      if (!confirm(`Delete ticket #${t.id}?`)) return;
      try {await api(`tickets/${t.id}`,'DELETE'); await refresh();} catch(e){$('message').textContent=e.message;}
    },'danger'));
  }
}
async function refresh() {
  try {
    const [all, cats, stats, overdue] = await Promise.all([api('tickets'),api('categories'),api('tickets/stats'),api('tickets/overdue')]);
    tickets=all.sort((a,b)=>b.id-a.id); categories=cats; overdueIds=new Set(overdue.map(t=>t.id));
    for(const key of ['open','inProgress','resolved']) $(key).textContent=stats[key]; $('overdue').textContent=overdue.length;
    $('categories').textContent=cats.length ? cats.map(c=>c.name).join(' · ') : 'No categories yet. Add one above.';
    $('message').textContent=''; render();
  }catch(e){$('message').textContent='Unable to load tickets: '+e.message;}
}
function edit(t = {}) {
  $('ticketForm').reset(); $('ticketId').value=t.id??''; $('formTitle').textContent=t.id?'Edit ticket':'New ticket';
  for(const key of ['title','description','reporter','assignee']) $(key).value=t[key]??'';
  $('priority').value=t.priority??'MEDIUM'; $('status').value=t.status??'OPEN'; $('dueDate').value=t.dueDate?.slice(0,16)??'';
  $('category').replaceChildren(new Option('Uncategorized','')); for(const c of categories) $('category').add(new Option(c.name,c.id));
  $('category').value=t.category?.id??''; $('formError').textContent=''; $('ticketDialog').showModal();
}
$('newTicket').onclick=()=>edit(); $('cancel').onclick=()=>$('ticketDialog').close(); $('search').oninput=render; $('filter').onchange=render; $('refresh').onclick=refresh;
$('ticketForm').onsubmit=async e=>{
  e.preventDefault(); const id=$('ticketId').value;
  const data={}; for(const key of ['title','description','reporter','assignee','priority','status']) data[key]=$(key).value.trim();
  data.category={id:$('category').value ? Number($('category').value) : null}; data.dueDate=$('dueDate').value || null;
  try{await api(id?`tickets/${id}`:'tickets',id?'PUT':'POST',data); $('ticketDialog').close(); await refresh();}catch(err){$('formError').textContent=err.message;}
};
$('categoryForm').onsubmit=async e=>{e.preventDefault();try{await api('categories','POST',{name:$('categoryName').value.trim()}); $('categoryForm').reset(); await refresh();}catch(err){$('message').textContent=err.message;}};
refresh();
