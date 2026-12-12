package br.com.registromanutencao.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import br.com.registromanutencao.ui.screens.ListaManutencaoScreen
import br.com.registromanutencao.ui.screens.NovaManutencaoScreen
import br.com.registromanutencao.ui.viewmodel.ListaManutencaoViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.Scaffold
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavType
import androidx.navigation.navArgument
import br.com.registromanutencao.ui.components.AppBottomBar
import br.com.registromanutencao.ui.screens.EquipamentosScreen
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import br.com.registromanutencao.ui.screens.EquipamentoScreen
import br.com.registromanutencao.ui.screens.EditarManutencaoScreen
import br.com.registromanutencao.ui.viewmodel.EquipamentoViewModel
import br.com.registromanutencao.ui.viewmodel.ApiTesteViewModel
import br.com.registromanutencao.ui.viewmodel.SyncViewModel

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    val viewModel: ListaManutencaoViewModel = viewModel()

    val equipamentoViewModel: EquipamentoViewModel = viewModel()

    val equipamentos by equipamentoViewModel
        .equipamentos
        .collectAsState()

    val manutencoes by viewModel
        .manutencoes
        .collectAsState()

    val apiTesteViewModel: ApiTesteViewModel = viewModel()

    val mensagemApi by apiTesteViewModel
        .mensagem
        .collectAsState()

    val testandoApi by apiTesteViewModel
        .testando
        .collectAsState()

    val syncViewModel: SyncViewModel = viewModel()

    val sincronizando by syncViewModel
        .sincronizando
        .collectAsState()

    val mensagemSync by syncViewModel
        .mensagem
        .collectAsState()

    val navBackStackEntry =
        navController.currentBackStackEntryAsState()

    val currentRoute =
        navBackStackEntry.value?.destination?.route
            ?: Screen.ListaManutencoes.route

    Scaffold(

        bottomBar = {

            AppBottomBar(
                selectedRoute = currentRoute,
                onNavigate = { route ->

                    navController.navigate(route) {

                        launchSingleTop = true

                        popUpTo(
                            navController.graph.startDestinationId
                        )
                    }
                }
            )
        }

    ) { padding ->

        NavHost(
            navController = navController,
            startDestination = Screen.ListaManutencoes.route,
            modifier = Modifier.padding(padding)
        ){

            composable(
                route = Screen.ListaManutencoes.route
            ) {

                ListaManutencaoScreen(
                    manutencoes = manutencoes,
                    onNovaManutencao = {
                        navController.navigate(
                            Screen.NovaManutencao.route
                        )
                    },
                    onEditarManutencao = { manutencaoId ->
                        navController.navigate(
                            Screen.EditarManutencao.criarRota(manutencaoId)
                        )
                    }
                )
            }

            composable(
                route = Screen.EditarManutencao.route,
                arguments = listOf(
                    navArgument("manutencaoId") { type = NavType.LongType }
                )
            ) { backStackEntry ->
                val manutencaoId = backStackEntry.arguments?.getLong("manutencaoId")
                val manutencao = manutencoes.firstOrNull { it.id == manutencaoId }
                EditarManutencaoScreen(
                    manutencao = manutencao,
                    onSalvar = { status, fotoUri, onSucesso, onErro ->
                        if (manutencaoId != null) {
                            viewModel.atualizarManutencao(
                                id = manutencaoId,
                                status = status,
                                fotoUri = fotoUri,
                                onSucesso = onSucesso,
                                onErro = onErro
                            )
                        }
                    },
                    onVoltar = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.NovaManutencao.route
            ) {

                NovaManutencaoScreen(
                    equipamentos = equipamentos,
                    onSalvar = { equipamentoId, defeito, prioridade, status, fotoUri,
                                 onSucesso, onErro ->
                        viewModel.cadastrarManutencao(
                            equipamentoId = equipamentoId,
                            defeito = defeito,
                            prioridade = prioridade,
                            status = status,
                            fotoUri = fotoUri,
                            onSucesso = onSucesso,
                            onErro = onErro
                        )
                    },
                    onVoltar = {
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = Screen.Equipamentos.route
            ) {
                EquipamentosScreen(
                    equipamentos = equipamentos,
                    onNovoEquipamento = {
                        navController.navigate(
                            Screen.NovoEquipamento.route
                        )
                    },

                    onEditarEquipamento = { equipamentoId ->
                        navController.navigate(
                            Screen.EditarEquipamento.criarRota(equipamentoId)
                        )
                    },

                    mensagemApi = mensagemApi,

                    testandoApi = testandoApi,

                    onTestarApi = {
                        apiTesteViewModel.testarConexao()
                    },
                    sincronizando = sincronizando,

                    mensagemSync = mensagemSync,

                    onSincronizar = {
                        syncViewModel.sincronizarAgora()
                    }
                )
            }

            composable(
                route = Screen.NovoEquipamento.route
            ) {
                EquipamentoScreen(
                    equipamentoId = null,
                    equipamento = null,
                    quantidadeManutencoes = 0,
                    onSalvar = { _, nome, patrimonio, localizacao,
                                 observacoes, onSucesso, onErro ->
                        equipamentoViewModel.cadastrarEquipamento(
                            nome = nome,
                            patrimonio = patrimonio,
                            localizacao = localizacao,
                            observacoes = observacoes,
                            onSucesso = onSucesso,
                            onErro = onErro
                        )
                    },
                    onExcluir = { _, _, onErro ->
                        onErro("Não é possível excluir um equipamento que ainda não foi salvo.")
                    },
                    onVoltar = {
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = Screen.EditarEquipamento.route,
                arguments = listOf(
                    navArgument("equipamentoId") { type = NavType.LongType }
                )
            ) { backStackEntry ->
                val equipamentoId = backStackEntry.arguments?.getLong("equipamentoId")
                    ?: return@composable
                val equipamento = equipamentos.firstOrNull { it.id == equipamentoId }
                val quantidadeManutencoesFlow = remember(equipamentoId) {
                    equipamentoViewModel.observarQuantidadeManutencoes(equipamentoId)
                }
                val quantidadeManutencoes by quantidadeManutencoesFlow.collectAsState(initial = 0)

                EquipamentoScreen(
                    equipamentoId = equipamentoId,
                    equipamento = equipamento,
                    quantidadeManutencoes = quantidadeManutencoes,
                    onSalvar = { id, nome, patrimonio, localizacao,
                                 observacoes, onSucesso, onErro ->
                        if (id != null) {
                            equipamentoViewModel.atualizarEquipamento(
                                id = id,
                                nome = nome,
                                patrimonio = patrimonio,
                                localizacao = localizacao,
                                observacoes = observacoes,
                                onSucesso = onSucesso,
                                onErro = onErro
                            )
                        } else {
                            onErro("Equipamento não encontrado.")
                        }
                    },
                    onExcluir = { id, onSucesso, onErro ->
                        equipamentoViewModel.excluirEquipamento(
                            id = id,
                            onSucesso = onSucesso,
                            onErro = onErro
                        )
                    },
                    onVoltar = { navController.popBackStack() }
                )
            }
        }
    }

}