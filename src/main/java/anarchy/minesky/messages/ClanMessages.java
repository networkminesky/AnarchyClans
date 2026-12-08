package anarchy.minesky.messages;

import anarchy.minesky.utils.Utils;

/**
 * Mensagens do módulo de Clãs (padrão vanilla / DonutSMP).
 * Placeholders: {player}, {target}, {clan}, {tag}, {role}, {amount}, {value}, {usage}, {action}, {limit}
 */
public final class ClanMessages {

    private ClanMessages() {
    }

    public static String format(String template, Object... pairs) {
        if (pairs.length % 2 != 0) {
            throw new IllegalArgumentException("Pares chave/valor inválidos em ClanMessages.format");
        }
        String result = template;
        for (int i = 0; i < pairs.length; i += 2) {
            String key = String.valueOf(pairs[i]);
            String value = pairs[i + 1] != null ? String.valueOf(pairs[i + 1]) : "";
            result = result.replace("{" + key + "}", value);
        }
        return result;
    }

    public static String tag(String rawTag) {
        return "&8[&7" + Utils.getTag(rawTag) + "&8]";
    }

    public static String tagPlain(String rawTag) {
        return Utils.getTag(rawTag);
    }

    public static String money(long amount) {
        return "&f$" + amount;
    }

    public static String moneyGreen(long amount) {
        return "&a$" + amount;
    }

    public static String clanLabel(String name, String rawTag) {
        return "&f" + name + " " + tag(rawTag);
    }

    // --- Erros gerais ---
    public static final String ERR_PLAYER_ONLY = "&cEste comando é exclusivo para jogadores.";
    public static final String ERR_NO_PERMISSION = "&cVocê não tem permissão para fazer isso.";
    public static final String ERR_VIP_CREATE = "&cApenas jogadores &eVIP+ &cpodem criar clãs. &7Adquira em &f/loja&7.";
    public static final String ERR_COMMAND_NOT_FOUND = "&cComando não encontrado. Use &f/clan ajuda&c.";
    public static final String ERR_ADMIN_SUB_NOT_FOUND = "&cSubcomando de admin não encontrado.";
    public static final String ERR_ADMIN_USAGE = "&cUse: &f/clan admin <subcomando>";
    public static final String ERR_USAGE = "&cUso: {usage}";
    public static final String ERR_INVALID_VALUE = "&cValor inválido.";
    public static final String ERR_INVALID_OPTION = "&cOpção inválida.";
    public static final String ERR_WAIT_TRANSACTION = "&cAguarde um momento antes de outra transação.";
    public static final String ERR_WAIT_RETRY = "&cAguarde antes de tentar novamente.";
    public static final String ERR_MENU_EXPIRED = "&cO contexto deste menu expirou.";
    public static final String ERR_CLAN_GONE = "&cEste clã não existe mais.";
    public static final String ERR_NOT_IN_CLAN = "&cVocê não pertence a um clã.";
    public static final String ERR_NOT_IN_CLAN_ANYMORE = "&cVocê não pertence mais a este clã.";
    public static final String ERR_ALREADY_IN_CLAN = "&cVocê já pertence a um clã.";
    public static final String ERR_NO_PERMISSION_ACTION = "&cVocê não tem mais permissão para esta ação.";
    public static final String ERR_INSUFFICIENT_BALANCE = "&cVocê não possui saldo suficiente.";
    public static final String ERR_CLAN_BANK_INSUFFICIENT = "&cO clã não possui saldo suficiente.";
    public static final String ERR_PLAYER_OFFLINE = "&cJogador não encontrado ou offline.";
    public static final String ERR_PLAYER_NOT_FOUND = "&cJogador &f{player} &cnão encontrado.";
    public static final String ERR_CLAN_TAG_NOT_FOUND = "&cNenhum clã encontrado com a tag &f{tag}&c.";
    public static final String ERR_NO_PENDING_REQUESTS = "&cVocê não tem pedidos pendentes.";
    public static final String ERR_NO_PENDING_REJECT = "&cVocê não tem pedidos pendentes para rejeitar.";
    public static final String ERR_NO_INVITES = "&cVocê não possui convites pendentes.";
    public static final String ERR_NUMERIC_AMOUNT = "&cInforme um valor numérico maior que zero.";
    public static final String ERR_TARGET_TAG_REQUIRED = "&cInforme a tag do clã alvo.";
    public static final String ERR_INVALID_TAG = "&cTag inválida.";
    public static final String ERR_NICK_REQUIRED = "&cInforme o nick do jogador.";

    // --- Criação / edição ---
    public static final String ERR_NAME_AND_TAG_REQUIRED = "&cDefina um nome e uma tag para o clã.";
    public static final String ERR_NAME_MAX = "&cO nome pode ter no máximo &f{limit} &ccaracteres.";
    public static final String ERR_TAG_MAX = "&cA tag pode ter no máximo &f{limit} &cletras.";
    public static final String ERR_CLAN_NAME_EXISTS = "&cJá existe um clã com o nome &f{clan}&c.";
    public static final String ERR_TAG_IN_USE = "&cA tag &f{tag} &cjá está em uso.";
    public static final String ERR_CREATE_COST = "&cVocê precisa de {amount} &cpara fundar um clã.";
    public static final String ERR_INVITE_COST = "&cVocê precisa de {amount} &cpara enviar um convite.";
    public static final String ERR_TAG_EDIT_COOLDOWN = "&cAguarde antes de editar a tag novamente.";
    public static final String ERR_TAG_INVALID = "&cDigite uma tag válida.";
    public static final String ERR_PLAYER_NAME_REQUIRED = "&cDigite o nome de um jogador.";
    public static final String ERR_TRANSFER_NOT_LEADER = "&cVocê não pode transferir a liderança.";
    public static final String ERR_ALREADY_LEADER = "&cVocê já é o líder do clã.";
    public static final String ERR_NOT_LEADER_ANYMORE = "&cVocê não é mais o líder do clã.";
    public static final String ERR_TARGET_NOT_IN_CLAN = "&cEste jogador não pertence ao seu clã.";
    public static final String ERR_MEMBER_NOT_IN_CLAN = "&cEste jogador não pertence mais ao clã.";

    // --- Liderança / cargos ---
    public static final String ERR_LEADERS_ONLY = "&cApenas líderes podem fazer isso.";
    public static final String ERR_LEADERS_EDIT = "&cApenas líderes podem editar o clã.";
    public static final String ERR_LEADERS_ALLIANCE = "&cApenas líderes podem gerenciar alianças.";
    public static final String ERR_LEADERS_RIVAL = "&cApenas líderes podem gerenciar rivalidades.";
    public static final String ERR_LEADERS_BANK_WITHDRAW = "&cApenas líderes podem sacar do banco do clã.";
    public static final String ERR_LEADERS_DISBAND = "&cApenas o líder pode desfazer o clã.";
    public static final String ERR_LEADERS_ACCEPT_ALLY = "&cApenas líderes podem aceitar alianças.";
    public static final String ERR_LEADERS_ACCEPT_PEACE = "&cApenas líderes podem aceitar pedidos de paz.";
    public static final String ERR_LEADERS_REJECT_ALLY = "&cApenas líderes podem rejeitar pedidos de aliança.";
    public static final String ERR_LEADERS_REJECT_PEACE = "&cApenas líderes podem rejeitar pedidos de paz.";
    public static final String ERR_LEADERS_BANNER = "&cApenas líderes podem alterar o estandarte do clã.";
    public static final String ERR_LEADERS_DEMOTE = "&cApenas líderes podem rebaixar membros.";
    public static final String ERR_CAPTAINS_PROMOTE = "&cApenas capitães ou superiores podem promover membros.";
    public static final String ERR_CAPTAINS_DEMOTE = "&cApenas capitães ou superiores podem rebaixar membros.";
    public static final String ERR_CAPTAINS_KICK = "&cApenas capitães ou superiores podem expulsar membros.";
    public static final String ERR_CAPTAINS_INVITE = "&cVocê não tem permissão para convidar membros.";
    public static final String ERR_CAPTAINS_TRUST = "&cApenas capitães ou superiores podem confiar membros.";
    public static final String ERR_CANNOT_PROMOTE = "&cVocê não pode mais promover este membro.";
    public static final String ERR_CANNOT_DEMOTE = "&cVocê não pode mais rebaixar este membro.";
    public static final String ERR_CANNOT_DEMOTE_LEADER = "&cVocê não pode rebaixar o líder.";
    public static final String ERR_CANNOT_KICK_SELF = "&cVocê não pode expulsar a si mesmo.";
    public static final String ERR_CANNOT_KICK_LEADER = "&cVocê não pode expulsar o líder.";
    public static final String ERR_CANNOT_KICK_MEMBER = "&cVocê não pode expulsar este membro.";
    public static final String ERR_CANNOT_KICK_SELF_CMD = "&cVocê não pode expulsar a si mesmo. Use &f/clan sair&c.";
    public static final String ERR_CANNOT_KICK_HIGHER = "&cVocê só pode expulsar membros com cargo inferior ao seu.";
    public static final String ERR_CANNOT_PROMOTE_SELF = "&cVocê não pode promover a si mesmo.";
    public static final String ERR_CANNOT_DEMOTE_SELF = "&cVocê não pode rebaixar a si mesmo.";
    public static final String ERR_CANNOT_INVITE_SELF = "&cVocê não pode convidar a si mesmo.";
    public static final String ERR_CANNOT_TRUST_SELF = "&cVocê não pode confiar a si mesmo.";
    public static final String ERR_ROLE_ALREADY = "&cEste membro já possui o cargo &f{role}&c.";
    public static final String ERR_ROLE_LOWEST = "&cEste membro já está no cargo mais baixo (Recruta).";
    public static final String ERR_ROLE_INVALID = "&cCargo inválido. Use: &fLíder, Sub-líder, Capitão, Recrutador, Leal, Membro ou Recruta&c.";
    public static final String ERR_PROMOTE_PERMISSION = "&cVocê não tem permissão para promover alguém para esse cargo.";

    // --- Saída / dissolução ---
    public static final String ERR_LEAVE_AS_LEADER = "&cVocê é o líder. Transfira a liderança ou use &f/clan desbandar&c.";
    public static final String ERR_LEAVE_NOT_MEMBER = "&cVocê não faz mais parte deste clã.";
    public static final String ERR_DISBAND_PERMISSION = "&cVocê não tem mais permissão para desfazer este clã.";

    // --- Convites / membros ---
    public static final String ERR_MEMBER_LIMIT = "&cO clã atingiu o limite de membros (&f{limit}&c).";
    public static final String ERR_TARGET_IN_CLAN = "&cEste jogador já está no seu clã.";
    public static final String ERR_TARGET_HAS_CLAN = "&cEste jogador já pertence a um clã.";
    public static final String ERR_INVITE_PENDING = "&cEste jogador já possui um convite pendente do seu clã.";
    public static final String ERR_ACCEPT_HAS_CLAN = "&cVocê já pertence a um clã. Saia dele antes de aceitar outro convite.";
    public static final String ERR_INVITE_CLAN_GONE = "&cO clã do convite não existe mais.";
    public static final String ERR_REQUESTER_NOT_FOUND = "&cO clã solicitante não foi encontrado.";
    public static final String ERR_ALREADY_TRUSTED = "&cEste jogador já é confiado (cargo atual: &f{role}&c).";

    // --- Diplomacia ---
    public static final String ERR_OWN_CLAN = "&cVocê não pode fazer isso com o seu próprio clã.";
    public static final String ERR_ALLY_IS_RIVAL = "&cVocê não pode se aliar a um clã rival. Remova a rivalidade antes.";
    public static final String ERR_ALLY_EXISTS = "&cSeu clã já possui aliança com &f{clan}&c.";
    public static final String ERR_ALLY_REQUEST_SENT = "&cO pedido de aliança já foi enviado para este clã.";
    public static final String ERR_ALLY_NOT_FOUND = "&cSeu clã não possui aliança com &f{clan}&c.";
    public static final String ERR_RIVAL_IS_ALLY = "&cO clã &f{clan} &cé seu aliado. Rompa a aliança antes.";
    public static final String ERR_RIVAL_EXISTS = "&cSeu clã já é rival de &f{clan}&c.";
    public static final String ERR_RIVAL_NOT_FOUND = "&cSeu clã não possui rivalidade com &f{clan}&c.";
    public static final String ERR_PEACE_REQUEST_SENT = "&cO pedido de paz já foi enviado para este clã.";

    // --- Banco ---
    public static final String ERR_BANK_CREDIT_FAILED = "&cNão foi possível creditar o banco do clã.";
    public static final String ERR_BANK_DEPOSIT_FAILED = "&cErro ao depositar em sua conta.";
    public static final String INFO_BANK_BALANCE = "&7Saldo do clã: {amount}";

    // --- Banner / chat ---
    public static final String ERR_HOLD_BANNER = "&cSegure um estandarte na mão principal.";
    public static final String ERR_CHAT_RECRUIT = "&cRecrutas não podem usar este chat.";
    public static final String ERR_CHAT_EMPTY = "&cMensagem vazia.";
    public static final String ERR_CHAT_USAGE = "&cUso: &f/{cmd} <mensagem>";

    // --- Admin ---
    public static final String ERR_ADMIN_INVALID_TARGET = "&cTipo de alvo inválido. Use &fclans &cou &fjogadores&c.";
    public static final String ERR_ADMIN_INVALID_ACTION = "&cAção inválida. Opções: &fdeletar, editar ou resetar&c.";
    public static final String ERR_ADMIN_INVALID_FIELD = "&cCampo inválido.";
    public static final String ERR_ADMIN_NUMERIC = "&cO valor inserido deve ser numérico.";
    public static final String ERR_ADMIN_NEGATIVE = "&cO valor não pode ser negativo.";
    public static final String ERR_ADMIN_QUANTITY = "&cQuantidade inválida. Insira um número inteiro.";
    public static final String ERR_ADMIN_CANNOT_KICK_LEADER = "&cVocê não pode expulsar o líder. Transfira a liderança ou delete o clã.";
    public static final String ERR_ADMIN_ALREADY_LEADER = "&cEste jogador já é o líder do clã.";
    public static final String ERR_ADMIN_SPY_OPTION = "&cOpção inválida. Use &fativar &cou &fdesativar&c.";

    // --- Sucesso ---
    public static final String OK_LEFT_CLAN = "&aVocê saiu do clã.";
    public static final String OK_DISBANDED = "&aO clã foi desfeito com sucesso.";
    public static final String OK_CLAN_CREATED = "&aVocê fundou o clã &f{clan}&a com sucesso!";
    public static final String OK_TAG_CHANGED = "&aTag alterada para &f{tag}&a!";
    public static final String OK_DESC_UPDATED = "&aDescrição do clã atualizada!";
    public static final String OK_DESC_REMOVED = "&aDescrição removida.";
    public static final String OK_LEADERSHIP_TRANSFERRED = "&aLiderança transferida para &f{player}&a!";
    public static final String OK_PROMOTED_YOU = "&aVocê foi promovido a &f{role}&a no clã!";
    public static final String OK_PROMOTED_LEADER = "&aVocê foi promovido a líder do clã!";
    public static final String OK_DEMOTED_YOU = "&cVocê foi rebaixado para &f{role}&c.";
    public static final String OK_KICKED_YOU = "&cVocê foi expulso do clã &f{clan}&c.";
    public static final String OK_KICKED_ADMIN = "&cVocê foi expulso do clã &f{clan} &cpor um administrador.";
    public static final String OK_PROMOTED_TARGET = "&aVocê promoveu &f{player} &apara &f{role}&a.";
    public static final String OK_DEMOTED_TARGET = "&aVocê rebaixou &f{player} &apara &f{role}&a.";
    public static final String OK_KICKED_TARGET = "&aVocê expulsou &f{player} &ado clã.";
    public static final String OK_INVITE_SENT = "&aConvite enviado para &f{player}&a.";
    public static final String OK_INVITE_SENT_COST = "&aConvite enviado para &f{player}&a. &7Custo: {amount}";
    public static final String OK_JOINED_CLAN = "&aVocê entrou no clã &f{clan}&a!";
    public static final String OK_ALLY_SEALED = "&aAliança selada com &f{clan}&a!";
    public static final String OK_PEACE_SEALED = "&aPaz selada com &f{clan}&a!";
    public static final String OK_ALLY_REQUEST = "&aPedido de aliança enviado para &f{clan}&a!";
    public static final String OK_PEACE_REQUEST = "&aPedido de paz enviado para &f{clan}&a!";
    public static final String OK_RIVAL_DECLARED = "&aRivalidade declarada com &f{clan}&a!";
    public static final String OK_ALLY_BROKEN = "&7Aliança com &f{clan} &7rompida.";
    public static final String OK_REJECT_ALLY = "&cVocê rejeitou a aliança com &f{clan}&c.";
    public static final String OK_REJECT_ALLY_DISCARD = "&cPedido de aliança descartado.";
    public static final String OK_REJECT_PEACE = "&cVocê rejeitou o pedido de paz com &f{clan}&c.";
    public static final String OK_REJECT_PEACE_DISCARD = "&cPedido de paz descartado.";
    public static final String OK_REJECT_INVITE = "&cVocê rejeitou o convite do clã &f{clan}&c.";
    public static final String OK_REJECT_INVITE_DISCARD = "&cConvite de clã descartado.";
    public static final String OK_DEPOSIT = "&aVocê depositou {amount} &ano banco do clã. &7Saldo: {balance}";
    public static final String OK_WITHDRAW = "&aVocê sacou {amount} &ado banco do clã. &7Saldo: {balance}";
    public static final String OK_TRUST = "&aVocê confiou em &f{player}&a!";
    public static final String OK_TRUSTED = "&aVocê foi confiado e promovido a &fMembro &ano clã!";
    public static final String OK_BANNER = "&aEstandarte do clã atualizado com sucesso!";
    public static final String OK_RELOAD = "&aPlugin recarregado.";
    public static final String OK_SPY_ON = "&aModo espião ativado.";
    public static final String OK_SPY_OFF = "&cModo espião desativado.";

    // --- Broadcasts (clã) ---
    public static final String BC_PREFIX = "&8* ";
    public static final String BC_PROMOTED = "&f{player} &afoi promovido a &f{role} &apor &f{actor}&a.";
    public static final String BC_DEMOTED = "&f{player} &cfoi rebaixado para &f{role} &cpor &f{actor}&c.";
    public static final String BC_KICKED = "&f{player} &cfoi expulso do clã por &f{actor}&c.";
    public static final String BC_LEFT = "&f{player} &7saiu do clã.";
    public static final String BC_INVITED = "&f{player} &7foi convidado para o clã por &f{actor}&7.";
    public static final String BC_INVITE_REJECTED = "&f{player} &crejeitou o convite do clã.";
    public static final String BC_INVITE_EXPIRED = "&cO convite enviado para &f{player} &cexpirou.";
    public static final String BC_DEPOSIT = "&f{player} &7depositou {amount} &7no banco do clã.";
    public static final String BC_WITHDRAW = "&f{player} &7sacou {amount} &7do banco do clã.";
    public static final String BC_ALLY_REQUEST = "&f{player} &7enviou um pedido de aliança para &f{clan}&7.";
    public static final String BC_PEACE_REQUEST = "&f{player} &7enviou um pedido de paz para &f{clan}&7.";
    public static final String BC_ALLY_REJECTED_TARGET = "&cO pedido de aliança enviado para &f{clan} &cfoi rejeitado.";
    public static final String BC_ALLY_REJECTED_OWN = "&f{player} &crejeitou o pedido de aliança do clã &f{clan}&c.";
    public static final String BC_PEACE_REJECTED_TARGET = "&cO pedido de paz enviado para &f{clan} &cfoi rejeitado.";
    public static final String BC_PEACE_REJECTED_OWN = "&f{player} &crejeitou o pedido de paz do clã &f{clan}&c.";
    public static final String BC_ALLY_SEALED_SELF = "&aSeu clã selou uma aliança com &f{clan}&a.";
    public static final String BC_ALLY_SEALED_OTHER = "&aO clã &f{clan} &aselou uma aliança com seu clã.";
    public static final String BC_ALLY_BROKEN_TARGET = "&cA aliança com &f{clan} &cfoi rompida.";
    public static final String BC_ALLY_BROKEN_OWN = "&f{player} &7rompeu a aliança com &f{clan}&7.";
    public static final String BC_RIVAL_DECLARED_TARGET = "&cO clã &f{clan} &cdeclarou rivalidade contra seu clã.";
    public static final String BC_RIVAL_DECLARED_OWN = "&f{player} &7declarou rivalidade com o clã &f{clan}&7.";
    public static final String BC_PEACE_OWN = "&aO clã &f{clan} &aremoveu a rivalidade com seu clã.";
    public static final String BC_PEACE_OTHER = "&f{player} &7removeu a rivalidade com o clã &f{clan}&7.";
    public static final String BC_LEADERSHIP = "&f{player} &7assumiu a liderança do clã.";
    public static final String BC_BANNER = "&f{player} &7atualizou o estandarte do clã.";
    public static final String BC_TRUST = "&f{player} &7foi confiado e promovido a &fMembro &7por &f{actor}&7.";
    public static final String BC_AUTO_PROMOTE = "&f{player} &7atingiu 40 abates e foi promovido a &fMembro&7.";
    public static final String BC_REQUEST_EXPIRED = "&cO pedido de {action} enviado para &f{clan} &cexpirou.";
    public static final String BC_ADMIN_KICK = "&c{player} &7foi expulso por um administrador.";
    public static final String BC_ADMIN_DEMOTE = "&c{player} &7foi rebaixado para &f{role}&7.";

    // --- Broadcasts globais ---
    public static final String GLOBAL_CLAN_CREATED = "&f{player} &7fundou o clã {clan}.";
    public static final String GLOBAL_CLAN_JOINED = "&f{player} &7entrou no clã {clan}.";
    public static final String GLOBAL_CLAN_DISBANDED = "&7O clã {clan} &cfoi dissolvido pelo líder.";
    public static final String GLOBAL_FORCE_JOIN = "&f{player} &7entrou no clã {clan}.";

    // --- Chat ---
    public static final String CHAT_CLAN = "&a[Clã] &8[&7{role}&8] &f{player}&7: &f";
    public static final String CHAT_ALLY = "&7[Aliança] {tag} &8[&7{role}&8] &f{player}&7: &f";
    public static final String CHAT_SPY = "&7[Espião] {channel} &7{player}&8: &f";

    // --- Notificações (chat Java) ---
    public static final String NOTIFY_INVITE = "&7Você recebeu um convite para o clã {clan}&7.";
    public static final String NOTIFY_REQUEST = "&7O clã {clan} &7enviou um pedido de &f{action}&7.";
    public static final String NOTIFY_RESPONSE = "&7Resposta: ";
    public static final String NOTIFY_ACCEPT = "&a[Aceitar]";
    public static final String NOTIFY_REJECT = "&c[Recusar]";
    public static final String NOTIFY_ACCEPT_HOVER = "&aClique para aceitar";
    public static final String NOTIFY_REJECT_HOVER = "&cClique para recusar";
    public static final String NOTIFY_ACCEPT_INVITE_HOVER = "&aClique para aceitar o convite";
    public static final String NOTIFY_REJECT_INVITE_HOVER = "&cClique para recusar o convite";

    // --- Listagens (chat) ---
    public static final String LIST_MEMBERS_HEADER = "&7Membros de {clan}&7:";
    public static final String LIST_ALLIES_HEADER = "&7Alianças de {clan}&7:";
    public static final String LIST_RIVALS_HEADER = "&7Rivais de {clan}&7:";
    public static final String LIST_EMPTY_ALLIES = "&7Nenhuma aliança ativa.";
    public static final String LIST_EMPTY_RIVALS = "&7Nenhuma rivalidade ativa.";
    public static final String LIST_ENTRY = " &7• {clan}";
    public static final String LIST_MEMBER_ENTRY = " &7{index}. {status} &f{player} &8- &7{role}";
    public static final String LIST_HELP_LINE = " &f{usage} &8- &7{description}";
    public static final String LIST_HELP_HEADER = "&fComandos de clã";
    public static final String LIST_HELP_DIVIDER = "&8────────────────────────────";

    // --- Nível do clã ---
    public static final String LEVEL_UP = "&aSeu clã alcançou o nível &f{level}&a!";
    public static final String LEVEL_DOWN = "&cSeu clã caiu para o nível &f{level}&c.";

    // --- Admin feedback ---
    public static final String ADMIN_CLAN_DELETED = "&aClã &f{clan} &adeletado com sucesso.";
    public static final String ADMIN_CLAN_RESET = "&aDados do clã &f{clan} &aresetados.";
    public static final String ADMIN_LEVEL_SET = "&aNível do clã &f{clan} &adefinido para &f{value}&a.";
    public static final String ADMIN_XP_SET = "&aXP do clã &f{clan} &adefinido para &f{value}&a.";
    public static final String ADMIN_BALANCE_SET = "&aSaldo do clã &f{clan} &adefinido para {amount}&a.";
    public static final String ADMIN_LEADER_SET = "&aLiderança de &f{clan} &atransferida para &f{player}&a.";
    public static final String ADMIN_LEADER_NOTIFY = "&aVocê foi definido como líder do clã &f{clan}&a.";
    public static final String ADMIN_PLAYER_REMOVED = "&aJogador &f{player} &aremovido do clã &f{clan}&a.";
    public static final String ADMIN_STATS_RESET = "&aEstatísticas do jogador &f{player} &aresetadas.";
    public static final String ADMIN_KILLS_SET = "&aKills de &f{player} &adefinidas para &f{value}&a.";
    public static final String ADMIN_ROLE_SET = "&aCargo de &f{player} &adefinido para &f{role}&a.";
    public static final String ADMIN_BANK_ADD = "&aAdicionado {amount} &ano banco do clã &f{clan}&a.";
    public static final String ADMIN_BANK_REMOVE = "&aRemovido {amount} &ado banco do clã &f{clan}&a.";
    public static final String ADMIN_BANK_SET = "&aSaldo do clã &f{clan} &adefinido para {amount}&a.";
    public static final String ADMIN_BANK_RESET = "&aSaldo do clã &f{clan} &aresetado.";
    public static final String ADMIN_BANK_INFO = "&7Saldo do clã &f{clan}&7: {amount}";
    public static final String ADMIN_BANK_BC_ADD = "&7{amount} &7foram adicionados ao banco do clã.";
    public static final String ADMIN_BANK_BC_REMOVE = "&7{amount} &7foram retirados do banco do clã.";
    public static final String ADMIN_BANK_BC_SET = "&7O saldo do clã foi definido para {amount}&7.";
    public static final String ADMIN_BANK_BC_RESET = "&cO saldo do banco do clã foi resetado.";
    public static final String ADMIN_FORCE_JOIN = "&aVocê adicionou &f{player} &ao clã &f{clan} &acomo &f{role}&a.";
    public static final String ADMIN_FORCE_JOIN_TARGET = "&aVocê foi adicionado ao clã &f{clan} &acomo &f{role}&a.";
    public static final String ADMIN_FORCE_JOIN_REMOVED = "&7Removido do clã anterior &f{clan}&7.";
    public static final String ADMIN_PROMOTE = "&aVocê promoveu &f{player} &apara &f{role} &ano clã &f{clan}&a.";
    public static final String ADMIN_KICK = "&aVocê expulsou &f{player} &ado clã &f{clan}&a.";
    public static final String ADMIN_DEMOTE = "&aVocê rebaixou &f{player} &apara &f{role}&a.";
    public static final String ADMIN_MONGO_OK = "&aMongoDB conectado e operando.";
    public static final String ADMIN_MONGO_FAIL = "&cMongoDB não conectado.";

    public static String broadcast(String template, Object... pairs) {
        return BC_PREFIX + format(template, pairs);
    }
}
