import { API_BASE_URL } from "../api/fetchApi";

type EventHandlers = { [eventName: string]: (data: any) => void };

export function attachSse(
  path: string,
  handlers: EventHandlers,
  onError?: (error: any) => void,
  onOpen?: () => void,
  baseUrl: string = API_BASE_URL
): () => void {
  // cria ligação SSE
  const es = new EventSource(`${baseUrl}${path}`);

  es.onopen = () => {
    // notifica quando a ligação abre
    onOpen?.();
  };

  Object.entries(handlers).forEach(([eventName, handler]) => {
    es.addEventListener(eventName, (event) => {
      const msg = event as MessageEvent;

      try {
        // tenta parse JSON (payload normal)
        handler(JSON.parse(msg.data));
      } catch {
        // fallback para payload não-JSON
        handler(msg.data);
      }
    });
  });

  es.onerror = (error) => {
    // não fechar SSE aqui -> EventSource tenta reconectar sozinho
    onError?.(error);
  };

  return () => {
    // cleanup manual (troca de lobby/match, unmount, etc.)
    console.log("SSE CONTEXT FECHADO");
    es.close();
  };
}
