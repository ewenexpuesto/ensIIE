Sur l'apprentissage par renforcement :
De manière générale, on décrit souvent l'apprentissage par renforcement comme la science de la prise de décision séquentielle. L'agent observe un état courant, choisit une action, l'environnement renvoie un nouvel état et une récompense, puis l'agent met à jour sa stratégie pour améliorer ses choix futurs. Formellement, le problème est modélisé comme un processus de décision markovien $(S, A, P, R)$, où $S$ est l'ensemble des états possibles, $A$ l'ensemble des actions, $P(s,a,s')$ la probabilité de passer de $s$ à $s'$ en jouant $a$, et $R(s,a)$ la récompense reçue. Le "cerveau" de l'agent est la politique $\pi$, une fonction qui associe à chaque état une distribution sur les actions, et l'objectif est de trouver une politique optimale $\pi^*$ qui maximise la récompense cumulée au cours du temps.

Dans ce cadre, beaucoup d'algorithmes reposent sur l'équation de Bellman, qui relie la valeur d'un état à la valeur des états futurs. En Q-learning, plutôt que d'estimer la valeur d'un état $V(s)$, on estime la valeur d'un couple état-action $Q(s,a)$. La mise à jour classique s'écrit
\[
Q_{t+1}(s,a) = (1-\alpha) Q_t(s,a) + \alpha \Bigl[r + \gamma \, \max_{a'} Q_t(s',a')\Bigr],
\]
où $\alpha$ est le taux d'apprentissage, $r$ la récompense immédiate, $\gamma$ le facteur d'actualisation (entre 0 et 1) qui pondère l'importance du futur, et $s'$ le nouvel état. Intuitivement, on effectue une moyenne entre l'ancienne estimation $Q_t(s,a)$ et une nouvelle cible "récompense immédiate + meilleure valeur future" (compromis exploration-exploitation).

Dans la pratique, l'apprentissage par renforcement est souvent décrit comme un "apprentissage par essai-erreur" ou par mimétisme : l'agent observe l'état courant, choisit une action selon sa politique, l'environnement répond par un nouvel état et une récompense, et l'agent ajuste sa politique pour augmenter la probabilité des actions ayant conduit à de bonnes récompenses. Ces idées sont appliquées dans des domaines variés comme les jeux (Go, échecs, jeux vidéo), la robotique ou le contrôle industriel. Parmi les approches fondamentales, on trouve le Q-learning tabulaire, les Deep Q-Networks (DQN), qui combinent Q-learning et réseaux de neurones pour traiter des observations massives comme des images, et des méthodes de gradient de politique comme PPO (Proximal Policy Optimization), largement utilisées pour entraîner des robots et des agents complexes.

Un enjeu central de l'apprentissage par renforcement est le compromis entre exploration et exploitation. Exploiter signifie répéter les actions déjà connues comme efficaces, au risque de rester bloqué sur une stratégie sous-optimale ; explorer signifie essayer de nouvelles actions, au risque de perdre temporairement en performance. Ce dilemme est proche du compromis biais-variance en apprentissage supervisé : trop d'exploitation correspond à un fort biais (on ne découvre pas la vraie complexité de l'environnement), trop d'exploration à une forte variance (on se laisse perturber par du bruit). Des formules comme l'Upper Confidence Bound (UCB), $Q(a) + c \sqrt{\tfrac{\ln t}{N(a)}}$, ajoutent un terme d'incertitude $c \sqrt{\ln t / N(a)}$ pour encourager l'exploration des actions peu essayées tout en continuant d'exploiter les actions à forte récompense moyenne.

Un premier modèle fait des choix et vit dans l'espace.
Un second modèle distinct est entraîné sur ces comparaisons à l'aide du modèle de Bradley--Terry pour apprendre une fonction de récompense prédite qui attribue un score à chaque trajectoire compatible avec les préférences observées.
Un algorithme d'apprentissage par renforcement standard, comme TRPO ou A2C, entraîne l'agent à maximiser cette récompense prédite comme s'il s'agissait de la vraie récompense, tandis que de nouvelles préférences humaines sont régulièrement collectées et que le modèle de récompense est mis à jour en parallèle. La boucle complète est illustrée par le schéma ci-dessous

## Étape 1 : Interaction et trajectoires

L'agent génère une trajectoire $\tau$, séquence d'états et d'actions : $\tau = (s_0, a_0, s_1, a_1, \dots, s_k)$.

La probabilité d'une trajectoire dépend de la politique actuelle $\pi_{\theta}$ :
$$P(\tau|\pi) = \rho_0(s_0) \prod_{t=0}^{k-1} \pi_{\theta}(a_t|s_t) P(s_{t+1}|s_t, a_t)$$

## Étape 2 : Comparaisons humaines (Bradley-Terry)

On présente deux segments de trajectoires $(\sigma^1, \sigma^2)$ à l'humain. La probabilité qu'il préfère $\sigma^1$ à $\sigma^2$ suit une loi de Boltzmann :
$$P(\sigma^1 \succ \sigma^2) = \frac{\exp \sum r(s_t^1, a_t^1)}{\exp \sum r(s_t^1, a_t^1) + \exp \sum r(s_t^2, a_t^2)}$$

Plus la somme des récompenses pour $\sigma^1$ est élevée, plus l'humain le préfère.

## Étape 3 : Entraînement du modèle de récompense $r_{\psi}$

Un réseau de neurones paramétré par $\psi$ prédit $r_{\psi}(s, a)$. On l'entraîne sur les choix humains en minimisant l'entropie croisée :
$$L(\psi) = - \sum_{(\sigma^1, \sigma^2, \mu) \in \mathcal{D}} \left[\mu_1 \log P(\sigma^1 \succ \sigma^2) + \mu_2 \log P(\sigma^2 \succ \sigma^1)\right]$$

## Étape 4 : Optimisation de la politique (TRPO)

L'agent maximise l'espérance de la récompense prédite :
$$\max_{\theta} \mathbb{E}_{\tau \sim \pi_{\theta}} \left[ \sum r_{\psi}(s_t, a_t) \right]$$

TRPO ajoute une contrainte pour éviter les changements abruptes :
$$\text{Maximiser : } \mathbb{E} \left[ \frac{\pi_{\theta}(a|s)}{\pi_{\theta_{old}}(a|s)} \hat{A}(s, a) \right] \quad \text{s.c. } \mathbb{E}[\text{KL}(\pi_{\theta_{old}} \| \pi_{\theta})] \le \delta$$

## Synthèse : Deux optimisations parallèles

| Apprentissage supervisé | Renforcement |
|---|---|
| Ajuster $\psi$ pour minimiser l'entropie croisée | Ajuster $\theta$ pour maximiser $r_{\psi}$ |
| Apprendre les préférences humaines | Optimiser la politique |


La modélisation de la récompense s'appuie sur le modèle de Bradley--Terry. Celui-ci associe à chaque trajectoire $i$ un score positif $p_i$ et prédit la probabilité que l'humain préfère $i$ à $j$ par
\[
P(i > j) = \frac{p_i}{p_i + p_j}.
\]
En réécrivant $p_i = e^{u_i}$, on obtient
\[
P(i > j) = \frac{e^{u_i}}{e^{u_i} + e^{u_j}},
\]
forme très proche de la régression logistique et du système de classement Elo utilisé aux échecs. Dans l'article, ce principe est appliqué à des segments de trajectoires $\sigma^1, \sigma^2$ en sommant la récompense prédite le long de chaque clip~:
\[
\hat P[\sigma^1 \succ \sigma^2] = \frac{\exp \sum_t \hat r(o_t^1,a_t^1)}{\exp \sum_t \hat r(o_t^1,a_t^1) + \exp \sum_t \hat r(o_t^2,a_t^2)}.
\]
Les paramètres de la fonction de récompense $\hat r$ sont alors ajustés en minimisant une perte de type entropie croisée entre ces probabilités prédites et les choix humains observés~:
\[
\text{loss}(\hat r) = - \sum_{(\sigma^1,\sigma^2,\mu) \in \mathcal{D}} \bigl[\mu(1) \log \hat P[\sigma^1 \succ \sigma^2] + \mu(2) \log \hat P[\sigma^2 \succ \sigma^1]\bigr],
\]
où $\mu(1)$ et $\mu(2)$ pondèrent les deux issues possibles (préférence pour le premier ou pour le second segment). À partir des réponses des annotateurs sur ces duels de trajectoires, le réseau apprend ainsi une fonction de récompense continue compatible avec les préférences observées. Concrètement, on se retrouve avec un agent de deep RL (politique et valeur apprises par réseaux de neurones) guidé par un second réseau de neurones profond chargé de prédire la récompense à partir des préférences humaines.

La fonction de récompense est approchée par des réseaux profonds : convolutionnels pour Atari (entrée visuelle 84\,x\,84\,x\,4) et perceptrons multicouches pour les robots. L'entraînement est massivement parallélisé (environ 50 millions de pas de temps sur Atari, répartis sur plusieurs environnements en parallèle) et réutilise des algorithmes standard du deep RL comme A2C et TRPO, tout en apprenant simultanément la politique de l'agent et le modèle de récompense.

TRPO (\textit{Trust Region Policy Optimization}) est une méthode de gradient de politique qui contraint chaque mise à jour à rester dans une \og région de confiance \fg{} autour de la politique précédente, mesurée via la divergence de Kullback--Leibler. Cette contrainte garantit des améliorations plus stables de la performance, au prix de calculs plus coûteux.

A2C (\textit{Advantage Actor-Critic}) est une variante synchrone des méthodes acteur--critique~: un \og acteur \fg{} paramétrise la politique de l'agent et un \og critique \fg{} estime la valeur des états. La mise à jour de la politique utilise l'\textit{avantage}, c'est-à-dire l'écart entre la récompense obtenue et ce que le critique prédisait, ce qui réduit la variance et rend l'apprentissage plus efficace dans la pratique.