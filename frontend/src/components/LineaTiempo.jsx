import { Chart as ChartJS, Legend, LinearScale, LineElement, PointElement, Tooltip } from 'chart.js';
import { Scatter } from 'react-chartjs-2';
import { useApp } from '../context/app-context';
import { fmtAnio } from '../util/formato';

ChartJS.register(LinearScale, PointElement, LineElement, Tooltip, Legend);

const RIESGOS = [
  ['Bajo', '--bs-success'],
  ['Medio', '--bs-warning'],
  ['Alto', '--bs-danger'],
  ['Extremo', '--bs-dark'],
];

/** Destinos en escala logarítmica respecto al presente; el eje Y es el número de expediciones. */
export default function LineaTiempo({ puntos }) {
  const { catalogos, abrirDetalle } = useApp();
  const presente = catalogos.anioActual;
  if (!puntos?.length) return <p className="text-body-secondary mb-0">Registra épocas para verlas en la línea del tiempo.</p>;

  const css = getComputedStyle(document.documentElement);
  const x = (anio) => { const d = anio - presente; return Math.sign(d) * Math.log10(Math.abs(d) + 1); };
  const anioDeX = (v) => Math.round(presente + Math.sign(v) * (10 ** Math.abs(v) - 1));
  const maxY = Math.max(1, ...puntos.map((p) => p.expediciones)) + 1;

  const data = {
    datasets: [
      ...RIESGOS.map(([riesgo, color]) => ({
        label: `Riesgo ${riesgo.toLowerCase()}`,
        data: puntos.filter((p) => p.nivelRiesgo === riesgo).map((p) => ({ x: x(p.anio), y: p.expediciones, epoca: p })),
        backgroundColor: css.getPropertyValue(color),
        borderColor: css.getPropertyValue(color),
        pointRadius: 7,
        pointHoverRadius: 9,
      })),
      {
        label: 'Presente',
        data: [{ x: 0, y: 0 }, { x: 0, y: maxY }],
        showLine: true,
        borderColor: css.getPropertyValue('--bs-primary'),
        borderDash: [4, 4],
        borderWidth: 1,
        pointRadius: 0,
      },
    ],
  };

  const options = {
    responsive: true,
    maintainAspectRatio: false,
    scales: {
      x: { title: { display: true, text: 'Pasado  ←  presente  →  futuro' }, ticks: { callback: (v) => fmtAnio(anioDeX(v)), maxTicksLimit: 8 } },
      y: { title: { display: true, text: 'Expediciones' }, beginAtZero: true, max: maxY, ticks: { stepSize: 1 } },
    },
    plugins: {
      legend: { position: 'bottom', labels: { boxWidth: 10, filter: (i) => i.text !== 'Presente' } },
      tooltip: {
        filter: (i) => Boolean(i.raw.epoca),
        callbacks: { label: (c) => `${c.raw.epoca.nombre} · ${fmtAnio(c.raw.epoca.anio)} · ${c.raw.epoca.expediciones} expedición(es)` },
      },
    },
    onClick: (_, elementos) => {
      const el = elementos[0];
      const epoca = el && data.datasets[el.datasetIndex].data[el.index].epoca;
      if (epoca) abrirDetalle('epocas', epoca.id);
    },
    onHover: (e, elementos) => { e.native.target.style.cursor = elementos.length ? 'pointer' : 'default'; },
  };

  return <div className="linea-tiempo"><Scatter data={data} options={options} /></div>;
}
