import { useEffect } from "react";
import { API_BASE_URL } from "../api/fetchApi";

type EventHandlers = {
    [eventName: string]: (data: any) => void;
}

type UseSseOptions = {
    onError?: (error: any) => void;
}

export function useSseListener(
    path: string,
    handlers: EventHandlers,
    options?: UseSseOptions
) {
    useEffect(() => {
        console.log("SSE INICIADO")
        const eventSource = new EventSource(`${API_BASE_URL}${path}`);

        Object.entries(handlers).forEach(([eventName, handler]) => {
            eventSource.addEventListener(eventName, (event) => {
                const msg = event as MessageEvent;
                try {
                    handler(JSON.parse(msg.data));
                } catch (e) {
                    console.error("Error parsing SSE message:", e);
                }
            })
        })

        eventSource.onerror = (error) => {
            console.error("SSE Error:", error);
            options?.onError?.(error);
            eventSource.close();
        };

        return () => {
            console.log("SSE FECHADO")
            eventSource.close();
        };
    }, [path])
}