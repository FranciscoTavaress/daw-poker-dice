/*********************************************
 * Auxiliary Functions emulating IO latency
 */

function delay(delayInMs: number) {
  return new Promise((resolve) => {
    setTimeout(() => resolve(undefined), delayInMs);
  });
}
