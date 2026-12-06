import { createContext, useContext } from 'react';

export const AppContext = createContext(null);

/** Acceso al estado global: catálogos, estadísticas y acciones compartidas. */
export const useApp = () => useContext(AppContext);
