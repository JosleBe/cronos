export default function Encabezado({ titulo, icono, descripcion, children }) {
  return (
    <header className="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-4">
      <div>
        <h1 className="h3 mb-1">{icono && <i className={`bi ${icono} text-body-secondary me-2`} />}{titulo}</h1>
        {descripcion && <p className="text-body-secondary mb-0">{descripcion}</p>}
      </div>
      {children && <div className="d-flex gap-2">{children}</div>}
    </header>
  );
}
