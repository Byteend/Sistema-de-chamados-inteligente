const API_HOST = window.location.hostname || "localhost";
const API_URL = `http://${API_HOST}:8080/api/tickets`;

const STATUSES = ["ABERTO", "EM_ANDAMENTO", "RESOLVIDO", "CANCELADO"];
const STATUS_LABELS = {
  ABERTO: "Aberto",
  EM_ANDAMENTO: "Em andamento",
  RESOLVIDO: "Resolvido",
  CANCELADO: "Cancelado"
};
const PRIORITY_LABELS = {
  BAIXA: "Baixa",
  MEDIA: "Média",
  ALTA: "Alta",
  CRITICA: "Crítica"
};

let tickets = [];
let activeFilter = "TODOS";

function showFeedback(message, isSuccess) {
  $("#feedback")
    .text(message)
    .toggleClass("success", Boolean(isSuccess))
    .prop("hidden", false);
}

function clearFeedback() {
  $("#feedback").prop("hidden", true).text("").removeClass("success");
}

function responseMessage(xhr, fallback) {
  const body = xhr.responseJSON;
  if (body && typeof body.error === "string") {
    return body.error;
  }
  if (body && typeof body.message === "string") {
    return body.message;
  }
  return xhr.status ? `${fallback} (HTTP ${xhr.status}).` : fallback;
}

function setConnectionStatus(online) {
  $("#connection-dot")
    .toggleClass("online", online)
    .toggleClass("offline", !online);
  $("#connection-label").text(online ? "API conectada" : "API indisponível");
}

function statusClass(status) {
  return String(status || "").toLowerCase().replaceAll("_", "-");
}

function formatDate(value) {
  if (!value) {
    return "Data indisponível";
  }

  const date = new Date(value);
  if (Number.isNaN(date.getTime())) {
    return "Data indisponível";
  }

  return new Intl.DateTimeFormat("pt-BR", {
    dateStyle: "short",
    timeStyle: "short"
  }).format(date);
}

function updateStats() {
  $("#stat-total").text(tickets.length);
  $("#stat-open").text(tickets.filter((ticket) => ticket.status === "ABERTO").length);
  $("#stat-progress").text(tickets.filter((ticket) => ticket.status === "EM_ANDAMENTO").length);
  $("#stat-resolved").text(tickets.filter((ticket) => ticket.status === "RESOLVIDO").length);
}

function createStatusSelect(ticket) {
  const $select = $("<select>")
    .addClass("status-select")
    .attr("aria-label", `Alterar status do chamado ${ticket.id}`)
    .data("ticket-id", ticket.id);

  STATUSES.forEach((status) => {
    $("<option>")
      .val(status)
      .text(STATUS_LABELS[status])
      .prop("selected", ticket.status === status)
      .appendTo($select);
  });

  return $select;
}

function createTicketCard(ticket) {
  const status = STATUS_LABELS[ticket.status] || ticket.status || "Status desconhecido";
  const priority = PRIORITY_LABELS[ticket.priority] || ticket.priority || "Sem prioridade";
  const priorityKey = Object.prototype.hasOwnProperty.call(PRIORITY_LABELS, ticket.priority)
    ? ticket.priority
    : "BAIXA";
  const ticketNumber = String(ticket.id).padStart(5, "0");
  const $card = $("<article>").addClass(`ticket-card ticket-priority-${priorityKey.toLowerCase()}`);
  const $main = $("<div>").addClass("ticket-main");
  const $stub = $("<aside>")
    .addClass("ticket-stub")
    .attr("aria-label", `Canhoto do chamado ${ticket.id}`);
  const $top = $("<div>").addClass("ticket-card-top");
  const $badges = $("<div>").addClass("ticket-badges");
  const $footer = $("<div>").addClass("ticket-card-footer");
  const $actions = $("<div>").addClass("ticket-card-actions");

  $top.append($("<span>").addClass("ticket-id").text(`CHAMADO · ${ticketNumber}`));
  $top.append(
    $("<span>")
      .addClass("badge")
      .addClass(`badge-status-${statusClass(ticket.status)}`)
      .text(status)
  );

  $badges.append(
    $("<span>")
      .addClass("badge")
      .addClass(`badge-priority-${String(ticket.priority || "").toLowerCase()}`)
      .text(`Prioridade ${priority}`)
  );
  $badges.append(
    $("<span>")
      .addClass("badge badge-priority-baixa")
      .text(ticket.department || "Departamento não definido")
  );

  $stub.append($("<span>").addClass("ticket-stub-label").text("PROTOCOLO"));
  $stub.append($("<strong>").addClass("ticket-stub-number").text(ticketNumber));
  $stub.append($("<span>").addClass("ticket-stub-type").text("ATENDIMENTO"));
  $stub.append($("<span>").addClass("ticket-barcode").attr("aria-hidden", "true"));
  $stub.append($("<span>").addClass("ticket-stub-date").text(formatDate(ticket.createdAt)));
  $stub.append(
    $("<span>").addClass("ticket-notch ticket-notch-top").attr("aria-hidden", "true")
  );
  $stub.append(
    $("<span>").addClass("ticket-notch ticket-notch-bottom").attr("aria-hidden", "true")
  );

  $actions.append(createStatusSelect(ticket));
  $actions.append(
    $("<button>")
      .attr({ type: "button", "data-action": "edit" })
      .addClass("text-button")
      .data("ticket-id", ticket.id)
      .text("Editar")
  );
  $actions.append(
    $("<button>")
      .attr({ type: "button", "data-action": "delete" })
      .addClass("text-button delete")
      .data("ticket-id", ticket.id)
      .text("Excluir")
  );

  $footer.append($actions);

  $main.append($top);
  $main.append($("<h3>").addClass("ticket-title").text(ticket.title || "Chamado sem título"));
  $main.append($("<p>").addClass("ticket-description").text(ticket.description || ""));
  $main.append($badges);
  $main.append($footer);

  $card.append($main, $stub);

  return $card;
}

function renderTickets() {
  const query = $("#ticket-search").val().trim().toLocaleLowerCase("pt-BR");
  const filtered = tickets.filter((ticket) => {
    const matchesStatus = activeFilter === "TODOS" || ticket.status === activeFilter;
    const searchableText = `${ticket.title || ""} ${ticket.description || ""} ${ticket.department || ""} ${ticket.id}`
      .toLocaleLowerCase("pt-BR");
    return matchesStatus && searchableText.includes(query);
  });

  $("#visible-count").text(filtered.length);
  const $list = $("#tickets-list").empty();

  if (filtered.length === 0) {
    const hasTickets = tickets.length > 0;
    const title = hasTickets ? "Nenhum chamado encontrado" : "Ainda não há chamados";
    const detail = hasTickets
      ? "Tente mudar os filtros ou o termo da busca."
      : "Crie um chamado usando o formulário ao lado.";
    $list.append(
      $("<div>")
        .addClass("empty-state")
        .append($("<strong>").text(title))
        .append($("<span>").text(detail))
    );
    return;
  }

  filtered.forEach((ticket) => $list.append(createTicketCard(ticket)));
}

function loadTickets() {
  $("#refresh-tickets").prop("disabled", true);
  $.ajax({
    url: API_URL,
    method: "GET",
    dataType: "json"
  })
    .done((data) => {
      tickets = Array.isArray(data) ? data : [];
      setConnectionStatus(true);
      updateStats();
      renderTickets();
    })
    .fail((xhr) => {
      setConnectionStatus(false);
      showFeedback(responseMessage(xhr, "Não foi possível carregar os chamados."), false);
    })
    .always(() => {
      $("#refresh-tickets").prop("disabled", false);
    });
}

function findTicket(id) {
  return tickets.find((ticket) => Number(ticket.id) === Number(id));
}

$(function () {
  $("#ticket-title").on("input", function () {
    $("#title-count").text(`${this.value.length}/160`);
  });

  $("#create-form").on("submit", function (event) {
    event.preventDefault();
    clearFeedback();

    const $submit = $("#submit-ticket").prop("disabled", true);
    const payload = {
      title: $("#ticket-title").val().trim(),
      description: $("#ticket-description").val().trim()
    };

    $.ajax({
      url: API_URL,
      method: "POST",
      contentType: "application/json",
      dataType: "json",
      data: JSON.stringify(payload)
    })
      .done((ticket) => {
        this.reset();
        $("#title-count").text("0/160");
        showFeedback(`Chamado #${ticket.id} criado com sucesso.`, true);
        loadTickets();
      })
      .fail((xhr) => {
        showFeedback(responseMessage(xhr, "Não foi possível criar o chamado."), false);
      })
      .always(() => {
        $submit.prop("disabled", false);
      });
  });

  $("#ticket-search").on("input", renderTickets);

  $(".filter-tab").on("click", function () {
    activeFilter = $(this).data("filter");
    $(".filter-tab")
      .removeClass("active")
      .attr("aria-selected", "false");
    $(this).addClass("active").attr("aria-selected", "true");
    renderTickets();
  });

  $("#refresh-tickets").on("click", loadTickets);

  $("#go-to-form").on("click", () => {
    $("#ticket-title").trigger("focus");
    document.getElementById("create-panel").scrollIntoView({ behavior: "smooth", block: "center" });
  });

  $("#tickets-list").on("change", ".status-select", function () {
    const $select = $(this);
    const ticket = findTicket($select.data("ticket-id"));
    const newStatus = $select.val();

    if (!ticket || !STATUSES.includes(newStatus) || ticket.status === newStatus) {
      return;
    }

    $select.prop("disabled", true);
    $.ajax({
      url: `${API_URL}/${encodeURIComponent(ticket.id)}/status`,
      method: "PATCH",
      contentType: "application/json",
      dataType: "json",
      data: JSON.stringify({ status: newStatus })
    })
      .done(() => {
        clearFeedback();
        loadTickets();
      })
      .fail((xhr) => {
        showFeedback(responseMessage(xhr, "Não foi possível atualizar o status."), false);
        renderTickets();
      });
  });

  $("#tickets-list").on("click", '[data-action="edit"]', function () {
    const ticket = findTicket($(this).data("ticket-id"));
    if (!ticket) {
      return;
    }

    $("#edit-id").val(ticket.id);
    $("#edit-title").val(ticket.title);
    $("#edit-description").val(ticket.description);
    $("#edit-feedback").prop("hidden", true).text("");
    document.getElementById("edit-dialog").showModal();
  });

  $("#tickets-list").on("click", '[data-action="delete"]', function () {
    const ticket = findTicket($(this).data("ticket-id"));
    if (!ticket || !window.confirm(`Excluir o chamado #${ticket.id}? Esta ação não pode ser desfeita.`)) {
      return;
    }

    $.ajax({
      url: `${API_URL}/${encodeURIComponent(ticket.id)}`,
      method: "DELETE"
    })
      .done(() => {
        showFeedback(`Chamado #${ticket.id} excluído.`, true);
        loadTickets();
      })
      .fail((xhr) => {
        showFeedback(responseMessage(xhr, "Não foi possível excluir o chamado."), false);
      });
  });

  $("#edit-form").on("submit", function (event) {
    event.preventDefault();
    clearFeedback();

    const id = $("#edit-id").val();
    const $save = $("#save-edit").prop("disabled", true);
    const payload = {
      title: $("#edit-title").val().trim(),
      description: $("#edit-description").val().trim()
    };

    $.ajax({
      url: `${API_URL}/${encodeURIComponent(id)}`,
      method: "PUT",
      contentType: "application/json",
      dataType: "json",
      data: JSON.stringify(payload)
    })
      .done(() => {
        document.getElementById("edit-dialog").close();
        showFeedback(`Chamado #${id} atualizado com sucesso.`, true);
        loadTickets();
      })
      .fail((xhr) => {
        $("#edit-feedback")
          .text(responseMessage(xhr, "Não foi possível atualizar o chamado."))
          .prop("hidden", false);
      })
      .always(() => {
        $save.prop("disabled", false);
      });
  });

  $("#close-edit, #cancel-edit").on("click", () => {
    document.getElementById("edit-dialog").close();
  });

  loadTickets();
});
