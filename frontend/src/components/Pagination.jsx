export default function Pagination({ page, totalPages, onPageChange }) {

    if (totalPages <= 1) return null;

    // [1, 2, 3, ...] ud fra antal sider
    const pages = Array.from({ length: totalPages }, (_, i) => i + 1);

    return (
        <nav className="pagination" aria-label="Sider">
            <button className="btn btn--outline" disabled={page === 1}
                    onClick={() => onPageChange(page - 1)}>Forrige</button>

            {pages.map(p => (
                <button key={p}
                        className={p === page ? "btn" : "btn btn--outline"}
                        aria-current={p === page ? "page" : undefined} //fortæller skærmlæsere, hvilken side man er på.
                        onClick={() => onPageChange(p)}>
                    {p}
                </button>
            ))}

            <button className="btn btn--outline" disabled={page === totalPages}
                    onClick={() => onPageChange(page + 1)}>Næste</button>
        </nav>
    );
}