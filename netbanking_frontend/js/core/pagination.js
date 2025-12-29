function renderPagination(
    container,
    listSize,
    pageSize,
    currentPage,
    onPageChange
) {
    if (!container) return;

    container.innerHTML = "";

    const hasPrev = currentPage > 0;
    const hasNext = listSize === pageSize;

    /* ◀ Prev */
    const prev = document.createElement("button");
    prev.innerText = "Prev";
    prev.disabled = !hasPrev;
    prev.onclick = () => onPageChange(currentPage - 1);
    container.appendChild(prev);

    /* Page indicator */
    const pageInfo = document.createElement("span");
    pageInfo.className = "page-info";
    pageInfo.innerText = `Page ${currentPage + 1}`;
    container.appendChild(pageInfo);

    /* ▶ Next */
    const next = document.createElement("button");
    next.innerText = "Next";
    next.disabled = !hasNext;
    next.onclick = () => onPageChange(currentPage + 1);
    container.appendChild(next);
}
