import { createContext, useContext } from 'react';

// Holder id'et på den udstillingsdag brugeren står på (fx 7 i #/showday/7/rings).
// Sættes ét sted i App.jsx ud fra URL'en, så komponenter langt nede i træet
// (fx DogRow) kan hente det uden at det skal sendes som prop gennem hvert niveau.
// Værdien er null på sider uden showday i URL'en (fx #/shows, #/follows).
const ShowDayContext = createContext(null);

export function ShowDayProvider({ showDayId, children }) {
    // React 19: selve contexten kan bruges som provider (svarer til <ShowDayContext.Provider>).
    return <ShowDayContext value={showDayId}>{children}</ShowDayContext>;
}

export function useShowDayId() {
    return useContext(ShowDayContext);
}
