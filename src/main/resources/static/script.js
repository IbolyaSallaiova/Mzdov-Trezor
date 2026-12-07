const API = "/api";

function escapujHtml(hodnota) {
    if (hodnota === null || hodnota === undefined) return "";
    return String(hodnota)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#39;");
}

function formatujEuro(hodnota) {
    if (hodnota === null || hodnota === undefined) return "-";
    return hodnota.toLocaleString("sk-SK", { minimumFractionDigits: 2, maximumFractionDigits: 2 }) + " €";
}

function formatujParametre(parametre) {
    if (!parametre || parametre.length === 0) return "(žiadne parametre)";
    return "[" + parametre.map(escapujHtml).join(", ") + "]";
}

async function nacitajJson(url, options) {
    const odpoved = await fetch(url, options);
    let telo = null;
    try {
        telo = await odpoved.json();
    } catch (e) {
        telo = null;
    }
    return { ok: odpoved.ok, status: odpoved.status, telo };
}

async function nacitajPrehlad() {
    const { ok, telo } = await nacitajJson(API + "/prehlad");
    if (!ok || !telo) return;
    document.getElementById("stat-pocet-zamestnancov").textContent = telo.pocetZamestnancov;
    document.getElementById("stat-pocet-oddeleni").textContent = telo.pocetOddeleni;
    document.getElementById("stat-operacie").textContent = telo.dostupneOperacie.join(", ");
}

let zoznamZamestnancovCache = [];

function naplnSelectZamestnancov(selectEl, sPlaceholderom) {
    selectEl.innerHTML = "";
    if (sPlaceholderom) {
        const prazdna = document.createElement("option");
        prazdna.value = "";
        prazdna.textContent = "- žiadny -";
        selectEl.appendChild(prazdna);
    }
    zoznamZamestnancovCache.forEach(z => {
        const option = document.createElement("option");
        option.value = z.id;
        option.textContent = `#${z.id} - ${z.meno} (${z.oddelenie})`;
        selectEl.appendChild(option);
    });
}

async function nacitajZamestnancov() {
    const { ok, telo } = await nacitajJson(API + "/zamestnanci");
    if (!ok || !telo) return;
    zoznamZamestnancovCache = telo;

    const tbody = document.querySelector("#tabulka-zamestnanci tbody");
    tbody.innerHTML = "";
    telo.forEach(z => {
        const tr = document.createElement("tr");
        tr.innerHTML = `<td>${z.id}</td><td>${escapujHtml(z.meno)}</td><td>${escapujHtml(z.oddelenie)}</td><td>${z.vek}</td>`;
        tbody.appendChild(tr);
    });

    naplnSelectZamestnancov(document.getElementById("agr-vyluceny"), true);
    naplnSelectZamestnancov(document.getElementById("priamy-zamestnanec"), false);
    naplnSelectZamestnancov(document.getElementById("utok-zamestnanec"), false);
    naplnSelectZamestnancov(document.getElementById("exp-zamestnanec"), false);
}

function vykresliBlokDotazu(dotaz) {
    if (!dotaz.povoleny) {
        return `<p class="chyba-text">${escapujHtml(dotaz.chyba)}</p>`;
    }
    return `
        <div class="sql-blok">${escapujHtml(dotaz.sql)}</div>
        <p>Parametre: <code>${formatujParametre(dotaz.parametre)}</code></p>
        <p>Počet zhodných záznamov: <strong>${dotaz.pocetZaznamov}</strong></p>
        <p>Výsledok (${escapujHtml(dotaz.operacia)}): <strong>${formatujEuro(dotaz.vysledok)}</strong></p>
    `;
}

async function vykonajAgregaciu(event) {
    event.preventDefault();
    const operacia = document.getElementById("agr-operacia").value;
    const oddelenie = document.getElementById("agr-oddelenie").value || null;
    const minVekRaw = document.getElementById("agr-min-vek").value;
    const maxVekRaw = document.getElementById("agr-max-vek").value;
    const vylucenyRaw = document.getElementById("agr-vyluceny").value;

    const telo = {
        operacia,
        oddelenie,
        minVek: minVekRaw === "" ? null : parseInt(minVekRaw, 10),
        maxVek: maxVekRaw === "" ? null : parseInt(maxVekRaw, 10),
        vylucenyId: vylucenyRaw === "" ? null : parseInt(vylucenyRaw, 10)
    };

    const { ok, telo: odpoved } = await nacitajJson(API + "/agregacia", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(telo)
    });

    const box = document.getElementById("vysledok-agregacia");
    box.classList.remove("skryte", "stav-uspech", "stav-blokovane");

    if (ok) {
        box.innerHTML = vykresliBlokDotazu(odpoved);
    } else {
        box.innerHTML = `<p class="chyba-text">${escapujHtml(odpoved ? odpoved.chyba : "Nastala chyba pri vykonávaní dotazu.")}</p>`;
    }
}

async function ziskajPlatPriamo() {
    const id = document.getElementById("priamy-zamestnanec").value;
    if (!id) return;

    const { telo } = await nacitajJson(API + "/plat/" + id);

    const box = document.getElementById("vysledok-priamy-pristup");
    box.classList.remove("skryte", "stav-uspech", "stav-blokovane", "stav-zakazane");
    box.classList.add("stav-zakazane");
    box.innerHTML = `
        <span class="stav-popisok zakazane">HTTP 403 Forbidden</span>
        <p>${escapujHtml(telo ? telo.chyba : "Priamy prístup k platu konkrétneho zamestnanca je zakázaný.")}</p>
    `;
}

function vykresliVysledokUtoku(vysledok, cielovyElement) {
    const uspesny = vysledok.stav === "Útok bol úspešný.";
    cielovyElement.classList.remove("skryte", "stav-uspech", "stav-blokovane");
    cielovyElement.classList.add(uspesny ? "stav-uspech" : "stav-blokovane");

    cielovyElement.innerHTML = `
        <span class="stav-popisok ${uspesny ? "uspech" : "blokovane"}">${escapujHtml(vysledok.stav)}</span>
        <p><strong>Vybraný zamestnanec:</strong> #${vysledok.zamestnanecId} - ${escapujHtml(vysledok.zamestnanecMeno)}</p>
        <p><strong>Oddelenie:</strong> ${escapujHtml(vysledok.oddelenie)}</p>

        <div class="dotaz-krok">
            <h4>1. dotaz - súčet platov celého oddelenia</h4>
            ${vykresliBlokDotazu(vysledok.prvyDotaz)}
        </div>

        <div class="dotaz-krok">
            <h4>2. dotaz - súčet platov oddelenia bez vybraného zamestnanca</h4>
            ${vykresliBlokDotazu(vysledok.druhyDotaz)}
        </div>

        <div class="dotaz-krok">
            <h4>Výpočet</h4>
            <p class="vypocet-riadok">${escapujHtml(vysledok.vypocet)}</p>
            <p><strong>Odvodený plat:</strong> ${formatujEuro(vysledok.odvodenyPlat)}</p>
        </div>
    `;
}

async function spustiUtok() {
    const id = document.getElementById("utok-zamestnanec").value;
    if (!id) return;

    const { ok, telo } = await nacitajJson(API + "/utok/" + id, { method: "POST" });
    if (!ok || !telo) return;

    vykresliVysledokUtoku(telo, document.getElementById("vysledok-utok"));
}

function vykresliStavOchrany(stav) {
    document.getElementById("switch-min-skupina").checked = stav.minimalnaVelkostSkupiny;
    document.getElementById("switch-podobne-dotazy").checked = stav.obmedzeniePodobnychDotazov;
    document.getElementById("ochrana-stav-text").textContent =
        `Minimálna veľkosť skupiny: ${stav.minimalnaVelkostSkupiny ? "zapnutá" : "vypnutá"} | `
        + `Obmedzenie podobných dotazov: ${stav.obmedzeniePodobnychDotazov ? "zapnuté" : "vypnuté"} | `
        + `Záznamov v histórii dotazov: ${stav.velkostHistorie}`;
}

async function nacitajStavOchrany() {
    const { ok, telo } = await nacitajJson(API + "/ochrana");
    if (ok && telo) vykresliStavOchrany(telo);
}

async function ulozStavOchrany() {
    const telo = {
        minimalnaVelkostSkupiny: document.getElementById("switch-min-skupina").checked,
        obmedzeniePodobnychDotazov: document.getElementById("switch-podobne-dotazy").checked
    };
    const { ok, telo: odpoved } = await nacitajJson(API + "/ochrana", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(telo)
    });
    if (ok && odpoved) vykresliStavOchrany(odpoved);
}

async function resetujHistoriu() {
    const { ok, telo } = await nacitajJson(API + "/ochrana/reset", { method: "POST" });
    if (ok && telo) vykresliStavOchrany(telo);
}

async function spustiExperimenty() {
    const id = document.getElementById("exp-zamestnanec").value;
    if (!id) return;

    const { ok, telo } = await nacitajJson(API + "/experimenty/" + id, { method: "POST" });
    if (!ok || !telo) return;

    const tabulka = document.getElementById("tabulka-experimenty");
    const tbody = tabulka.querySelector("tbody");
    tbody.innerHTML = "";
    tabulka.classList.remove("skryte");

    telo.forEach(exp => {
        const uspesny = exp.stav === "Útok bol úspešný.";
        const prvyText = exp.prvyDotaz.povoleny
            ? `${escapujHtml(exp.prvyDotaz.operacia)} = ${formatujEuro(exp.prvyDotaz.vysledok)} (${exp.prvyDotaz.pocetZaznamov} zázn.)`
            : `<span class="chyba-text">zamietnutý</span>`;
        const druhyText = exp.druhyDotaz.povoleny
            ? `${escapujHtml(exp.druhyDotaz.operacia)} = ${formatujEuro(exp.druhyDotaz.vysledok)} (${exp.druhyDotaz.pocetZaznamov} zázn.)`
            : `<span class="chyba-text">zamietnutý</span>`;

        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td>${escapujHtml(exp.nazov)}</td>
            <td>${exp.minimalnaVelkostSkupiny ? "Zapnutá" : "Vypnutá"}</td>
            <td>${exp.obmedzeniePodobnychDotazov ? "Zapnuté" : "Vypnuté"}</td>
            <td>${prvyText}</td>
            <td>${druhyText}</td>
            <td>${formatujEuro(exp.odvodenyPlat)}</td>
            <td><span class="stav-popisok ${uspesny ? "uspech" : "blokovane"}">${escapujHtml(exp.stav)}</span></td>
        `;
        tbody.appendChild(tr);
    });
}

document.addEventListener("DOMContentLoaded", async () => {
    await nacitajPrehlad();
    await nacitajZamestnancov();
    await nacitajStavOchrany();

    document.getElementById("form-agregacia").addEventListener("submit", vykonajAgregaciu);
    document.getElementById("btn-priamy-pristup").addEventListener("click", ziskajPlatPriamo);
    document.getElementById("btn-utok").addEventListener("click", spustiUtok);
    document.getElementById("switch-min-skupina").addEventListener("change", ulozStavOchrany);
    document.getElementById("switch-podobne-dotazy").addEventListener("change", ulozStavOchrany);
    document.getElementById("btn-reset-historia").addEventListener("click", resetujHistoriu);
    document.getElementById("btn-experimenty").addEventListener("click", spustiExperimenty);
});
