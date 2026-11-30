/*
 * Banana Game – admin.js
 * ADMIN PAGE: a table of all players. Admins can make players admins (and back),
 * or delete a player. Every button sends a request; the SERVER decides if it is allowed.
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */

document.addEventListener("DOMContentLoaded", () => {
  document.getElementById("admin-refresh").addEventListener("click", loadAdminPlayers);
});

async function loadAdminPlayers() {
  const body = document.getElementById("admin-body");
  body.innerHTML = "";
  showAdminStatus("Loading players…");

  try {
    const players = await Backend.adminListPlayers();
    showAdminStatus(players.length === 0 ? "No players yet." : "");
    players.forEach((player, index) => body.appendChild(adminRow(player, index + 1)));
  } catch (error) {
    showAdminStatus(error.message);
  }
}

// One table row for one player
function adminRow(player, rank) {
  const tr = document.createElement("tr");
  addCell(tr, String(rank));
  addCell(tr, player.username);
  addCell(tr, player.role);
  addCell(tr, String(player.games));
  addCell(tr, String(player.bestScore));

  const actions = document.createElement("td");
  const makeAdmin = player.role !== "ADMIN";

  const roleBtn = document.createElement("button");
  roleBtn.className = "btn btn-small btn-outline";
  roleBtn.textContent = makeAdmin ? "Make admin" : "Make player";
  roleBtn.addEventListener("click", async () => {
    try {
      await Backend.adminChangeRole(player.id, makeAdmin ? "ADMIN" : "USER");
      loadAdminPlayers();
    } catch (error) {
      showAdminStatus(error.message);
    }
  });

  const deleteBtn = document.createElement("button");
  deleteBtn.className = "btn btn-small btn-outline";
  deleteBtn.textContent = "Delete";
  deleteBtn.addEventListener("click", async () => {
    if (!confirm("Delete " + player.username + " and all their scores? This cannot be undone.")) return;
    try {
      await Backend.adminDeletePlayer(player.id);
      loadAdminPlayers();
    } catch (error) {
      showAdminStatus(error.message);
    }
  });

  actions.append(roleBtn, " ", deleteBtn);
  tr.appendChild(actions);
  return tr;
}

// textContent (not innerHTML), so a username like <script> is shown as text, not run
function addCell(tr, text) {
  const td = document.createElement("td");
  td.textContent = text;
  tr.appendChild(td);
}

function showAdminStatus(text) {
  document.getElementById("admin-status").textContent = text;
}
